
package com.lovable.lovable_ai.entity;

import com.lovable.lovable_ai.constants.ProjectRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Schema(
        name = "ProjectMember",
        description = "Represents a user's membership in a project, including their assigned role, invitation details, and acceptance timestamp."
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Entity
@Table(name = "project_members")
public class ProjectMember {

    @Schema(
            description = "Composite identifier containing the project ID and user ID",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @EmbeddedId
    ProjectMemberId id;

    @Schema(
            description = "Project in which the user is a member"
    )
    @ManyToOne
    @MapsId("projectId")
    Project project;

    @Schema(
            description = "User who is a member of the project"
    )
    @ManyToOne
    @MapsId("userId")
    User user;

    @Schema(
            description = "Role assigned to the user within the project",
            example = "ADMIN"
    )
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    ProjectRole projectRole;

    @Schema(
            description = "Identifier or name of the user who sent the invitation",
            example = "admin@example.com"
    )
    String invitedBy;

    @Schema(
            description = "Timestamp when the project invitation was sent",
            example = "2026-12-16T12:30:00Z"
    )
    Instant invitedAt;

    @Schema(
            description = "Timestamp when the invited user accepted the invitation. Null if not yet accepted.",
            example = "2026-12-16T13:00:00Z",
            nullable = true
    )
    Instant acceptedAt;
}
