
package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.dto.deploy.DeployResponse;
import com.lovable.lovable_ai.service.DeployService;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.dsl.ExecListener;
import io.fabric8.kubernetes.client.dsl.ExecWatch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Manages application deployments using a pool of Kubernetes runner pods.
 *
 * Each project is assigned an available runner pod. Project files are synced
 * from MinIO, dependencies are installed, and the development server is started.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KubernetesDeploymentServiceImpl implements DeployService {

    private final KubernetesClient kubernetesClient;

    private static final String NAMESPACE = "lovable-apps";

    private static final String POOL_LABEL = "status";
    private static final String PROJECT_LABEL = "project-id";

    private static final String IDLE = "idle";
    private static final String BUSY = "busy";

    private static final String SYNCER_CONTAINER = "syncer";
    private static final String RUNNER_CONTAINER = "runner";

    private static final String REVERSE_PROXY_PORT = "8090";

    private static final long EXEC_TIMEOUT_MINUTES = 10;

    /**
     * Deploys a project using an existing runner or an available idle runner.
     *
     * @param projectId project identifier
     * @return deployment URL
     */
    @Override
    public DeployResponse deploy(UUID projectId) {

        log.info("Deployment requested for project: {}", projectId);

        String domain = "project-" + projectId + ".app.domain.com";

        Pod existingPod = findActivePod(projectId);

        if (existingPod != null) {
            log.info(
                    "Active runner already exists for project {}: {}",
                    projectId,
                    existingPod.getMetadata().getName()
            );

            return new DeployResponse(
                    "http://" + domain + ":" + REVERSE_PROXY_PORT
            );
        }

        return claimAndStartNewPod(projectId, domain);
    }

    /**
     * Claims an idle runner and starts the project on it.
     */
    private DeployResponse claimAndStartNewPod(UUID projectId, String domain) {

        Pod pod = kubernetesClient.pods()
                .inNamespace(NAMESPACE)
                .withLabel(POOL_LABEL, IDLE)
                .list()
                .getItems()
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn(
                            "No idle runner available for project: {}",
                            projectId
                    );

                    return new IllegalStateException(
                            "No idle runner available. Please scale up the runner pool."
                    );
                });

        String podName = pod.getMetadata().getName();

        log.info(
                "Claiming runner pod {} for project {}",
                podName,
                projectId
        );

        try {

            // Assign the runner to this project.
            kubernetesClient.pods()
                    .inNamespace(NAMESPACE)
                    .withName(podName)
                    .edit(currentPod -> {

                        Map<String, String> labels =
                                currentPod.getMetadata().getLabels();

                        if (labels == null) {
                            labels = new HashMap<>();
                            currentPod.getMetadata().setLabels(labels);
                        }

                        // Verify that the pod is still available.
                        if (!IDLE.equals(labels.get(POOL_LABEL))) {
                            throw new IllegalStateException(
                                    "Runner pod is no longer available: " + podName
                            );
                        }

                        labels.put(POOL_LABEL, BUSY);
                        labels.put(PROJECT_LABEL, projectId.toString());

                        return currentPod;
                    });

            log.info(
                    "Runner pod {} successfully assigned to project {}",
                    podName,
                    projectId
            );

            // Step 1: Initial project file synchronization.
            String initialSyncCommand = String.format(
                    "mc mirror --overwrite myminio/projects/%s/ /app/",
                    projectId
            );

            log.info(
                    "Starting initial file synchronization for project {}",
                    projectId
            );

            execCommand(
                    podName,
                    SYNCER_CONTAINER,
                    initialSyncCommand
            );

            // Step 2: Start continuous file synchronization.
            String watchCommand = String.format(
                    "nohup mc mirror --overwrite --watch myminio/projects/%s/ /app/ > /app/sync.log 2>&1 < /dev/null &",
                    projectId
            );

            execCommand(
                    podName,
                    SYNCER_CONTAINER,
                    watchCommand
            );

            // Step 3: Install project dependencies.
            log.info(
                    "Installing project dependencies in runner {}",
                    podName
            );

            execCommand(
                    podName,
                    RUNNER_CONTAINER,
                    "cd /app && npm install"
            );

            // Step 4: Start the Vite development server.
            String startCommand =
                    "cd /app && nohup npm run dev -- --host 0.0.0.0 --port 5173 > /app/dev.log 2>&1 < /dev/null &";

            log.info(
                    "Starting development server for project {}",
                    projectId
            );

            execCommand(
                    podName,
                    RUNNER_CONTAINER,
                    startCommand
            );

            String deploymentUrl =
                    "http://" + domain + ":" + REVERSE_PROXY_PORT;

            log.info(
                    "Deployment startup commands completed for project {}. URL: {}",
                    projectId,
                    deploymentUrl
            );

            return new DeployResponse(deploymentUrl);

        } catch (Exception ex) {

            log.error(
                    "Deployment failed for project {} on runner {}",
                    projectId,
                    podName,
                    ex
            );

            releasePod(podName, projectId);

            throw new IllegalStateException(
                    "Failed to deploy project: " + projectId,
                    ex
            );
        }
    }

    /**
     * Executes a command inside a Kubernetes container and waits for completion.
     *
     * @param podName target pod
     * @param container target container
     * @param command shell command
     */
    private void execCommand(
            String podName,
            String container,
            String command
    ) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayOutputStream error = new ByteArrayOutputStream();

        CompletableFuture<Integer> exitCode = new CompletableFuture<>();

        log.debug(
                "Executing deployment command in pod {} and container {}",
                podName,
                container
        );

        try (ExecWatch ignored = kubernetesClient.pods()
                .inNamespace(NAMESPACE)
                .withName(podName)
                .inContainer(container)
                .writingOutput(output)
                .writingError(error)
                .usingListener(new ExecListener() {

                    @Override
                    public void onClose(int code, String reason) {
                        exitCode.complete(code);
                    }
                })
                .exec("sh", "-c", command)) {

            int code = exitCode.get(
                    EXEC_TIMEOUT_MINUTES,
                    TimeUnit.MINUTES
            );

            if (code != 0) {

                String errorMessage = error.toString(
                        StandardCharsets.UTF_8
                );

                log.error(
                        "Command execution failed in pod {}. Container: {}, Exit code: {}",
                        podName,
                        container,
                        code
                );

                throw new IllegalStateException(
                        "Pod command execution failed with exit code: " + code
                                + (errorMessage.isBlank()
                                ? ""
                                : ". Error: " + errorMessage)
                );
            }

            log.debug(
                    "Command executed successfully in pod {} and container {}",
                    podName,
                    container
            );

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Pod command execution was interrupted",
                    ex
            );

        } catch (Exception ex) {

            log.error(
                    "Command execution failed in pod {} and container {}",
                    podName,
                    container,
                    ex
            );

            throw new IllegalStateException(
                    "Pod execution failed",
                    ex
            );
        }
    }

    /**
     * Finds an already assigned and running pod for the given project.
     */
    private Pod findActivePod(UUID projectId) {

        return kubernetesClient.pods()
                .inNamespace(NAMESPACE)
                .withLabel(PROJECT_LABEL, projectId.toString())
                .withLabel(POOL_LABEL, BUSY)
                .list()
                .getItems()
                .stream()
                .filter(pod ->
                        pod.getStatus() != null
                                && "Running".equals(pod.getStatus().getPhase())
                )
                .findFirst()
                .orElse(null);
    }

    /**
     * Releases a runner after deployment failure.
     *
     * The pod is returned to the idle pool rather than deleted.
     */
    private void releasePod(String podName, UUID projectId) {

        try {

            kubernetesClient.pods()
                    .inNamespace(NAMESPACE)
                    .withName(podName)
                    .edit(pod -> {

                        Map<String, String> labels =
                                pod.getMetadata().getLabels();

                        if (labels != null) {
                            labels.put(POOL_LABEL, IDLE);
                            labels.remove(PROJECT_LABEL);
                        }

                        return pod;
                    });

            log.info(
                    "Runner pod {} released after deployment failure for project {}",
                    podName,
                    projectId
            );

        } catch (Exception ex) {

            log.error(
                    "Failed to release runner pod {} for project {}",
                    podName,
                    projectId,
                    ex
            );
        }
    }
}
