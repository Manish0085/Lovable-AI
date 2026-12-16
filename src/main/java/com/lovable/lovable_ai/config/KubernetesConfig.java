package com.lovable.lovable_ai.config;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class responsible for initializing
 * the Kubernetes client used by the application.
 *
 * The client uses the Fabric8 Kubernetes Client's default configuration,
 * which supports kubeconfig files and in-cluster configuration.
 */
@Slf4j
@Configuration
public class KubernetesConfig {

    /**
     * Creates a KubernetesClient bean.
     *
     * @return configured Kubernetes client instance
     */
    @Bean(destroyMethod = "close")
    public KubernetesClient kubernetesClient() {

        log.info("Initializing Kubernetes client");

        return new KubernetesClientBuilder()
                .build();
    }
}