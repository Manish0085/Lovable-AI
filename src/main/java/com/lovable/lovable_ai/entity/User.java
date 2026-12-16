
package com.lovable.lovable_ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.UUID;

@Schema(
        name = "User",
        description = "Represents an application user with authentication credentials, profile information, Stripe customer details, and account lifecycle timestamps."
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@Entity
@Table(name = "users")
public class User implements UserDetails {

    @Schema(
            description = "Unique identifier of the user",
            example = "550e8400-e29b-41d4-a716-446655440000",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Schema(
            description = "Username used for authentication",
            example = "manish_kumar"
    )
    String username;

    @Schema(
            description = "Encrypted password used for authentication. Never expose this field in API responses.",
            accessMode = Schema.AccessMode.WRITE_ONLY,
            example = "********"
    )
    String password;

    @Schema(
            description = "Full name of the user",
            example = "Manish Kumar"
    )
    String name;

    @Schema(
            description = "URL of the user's profile avatar",
            example = "https://example.com/avatar.png"
    )
    String avatarUrl;

    @Schema(
            description = "Unique Stripe customer identifier associated with the user",
            example = "cus_AbCdEfGhIjKlMnO"
    )
    @Column(unique = true)
    String stripeCustomerId;

    @Schema(
            description = "Timestamp when the user account was created",
            example = "2026-12-16T12:30:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @CreationTimestamp
    Instant createAt;

    @Schema(
            description = "Timestamp when the user account was last updated",
            example = "2026-12-16T13:45:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    @UpdateTimestamp
    Instant updatedAt;

    @Schema(
            description = "Timestamp when the user account was soft deleted. Null indicates an active account.",
            example = "2026-12-16T14:00:00Z",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    Instant deletedAt;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }
}
