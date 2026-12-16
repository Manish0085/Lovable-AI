
package com.lovable.lovable_ai.controller;

import com.lovable.lovable_ai.dto.member.InviteMemberRequest;
import com.lovable.lovable_ai.dto.member.MemberResponse;
import com.lovable.lovable_ai.dto.member.UpdateMemberRoleRequest;
import com.lovable.lovable_ai.service.ProjectMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/projects/{projectId}/members")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Tag(
        name = "Project Members",
        description = "APIs for managing project members, sending invitations, updating member roles, and removing members."
)
@SecurityRequirement(name = "bearerAuth")
public class ProjectMemberController {

    ProjectMemberService projectMemberService;

    @Operation(
            summary = "Get project members",
            description = "Retrieves all members associated with the specified project."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Project members retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Access denied to this project"),
            @ApiResponse(responseCode = "404", description = "Project not found")
    })
    @GetMapping
    public ResponseEntity<List<MemberResponse>> getProjectMembers(
            @PathVariable UUID projectId
    ) {

        log.debug("Fetching members for project: {}", projectId);

        List<MemberResponse> members =
                projectMemberService.getProjectMembers(projectId);

        log.debug(
                "Successfully retrieved {} members for project: {}",
                members.size(),
                projectId
        );

        return ResponseEntity.ok(members);
    }

    @Operation(
            summary = "Invite a project member",
            description = "Sends an invitation to a user to join the specified project."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Member invitation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid invitation details"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions to invite members"),
            @ApiResponse(responseCode = "404", description = "Project or user not found"),
            @ApiResponse(responseCode = "409", description = "User is already a project member")
    })
    @PostMapping
    public ResponseEntity<MemberResponse> inviteMember(
            @PathVariable UUID projectId,
            @RequestBody @Valid InviteMemberRequest request
    ) {

        log.info("Processing member invitation for project: {}", projectId);

        MemberResponse response =
                projectMemberService.inviteMember(projectId, request);

        log.info("Member invitation created successfully for project: {}", projectId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Update project member role",
            description = "Updates the role assigned to an existing member within the specified project."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Member role updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid role information"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions to update member roles"),
            @ApiResponse(responseCode = "404", description = "Project or member not found")
    })
    @PatchMapping("/{memberId}")
    public ResponseEntity<MemberResponse> updateMemberRole(
            @PathVariable UUID projectId,
            @PathVariable UUID memberId,
            @RequestBody @Valid UpdateMemberRoleRequest request
    ) {

        log.info(
                "Updating role for member: {} in project: {}",
                memberId,
                projectId
        );

        MemberResponse response =
                projectMemberService.updateMemberRole(projectId, memberId, request);

        log.info(
                "Successfully updated role for member: {} in project: {}",
                memberId,
                projectId
        );

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Remove project member",
            description = "Removes a specific member from the specified project."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Member removed successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions to remove members"),
            @ApiResponse(responseCode = "404", description = "Project or member not found")
    })
    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> deleteMember(
            @PathVariable UUID projectId,
            @PathVariable UUID memberId
    ) {

        log.info(
                "Removing member: {} from project: {}",
                memberId,
                projectId
        );

        projectMemberService.removeProjectMember(projectId);

        log.info(
                "Successfully removed member: {} from project: {}",
                memberId,
                projectId
        );

        return ResponseEntity.noContent().build();
    }
}
