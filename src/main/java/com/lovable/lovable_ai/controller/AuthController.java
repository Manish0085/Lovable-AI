
package com.lovable.lovable_ai.controller;

import com.lovable.lovable_ai.dto.auth.AuthResponse;
import com.lovable.lovable_ai.dto.auth.LoginRequest;
import com.lovable.lovable_ai.dto.auth.SignupRequest;
import com.lovable.lovable_ai.dto.auth.UserProfileResponse;
import com.lovable.lovable_ai.entity.User;
import com.lovable.lovable_ai.service.AuthService;
import com.lovable.lovable_ai.service.UserService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Validated
@Tag(
        name = "Authentication",
        description = "APIs for user registration, authentication, and profile management."
)
public class AuthController {

    AuthService authService;
    UserService userService;

    @Operation(
            summary = "Register a new user",
            description = "Creates a new user account and returns authentication details."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid registration details"),
            @ApiResponse(responseCode = "409", description = "User already exists")
    })
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(
            @RequestBody @Valid SignupRequest request
    ) {
        log.debug("Processing user signup request");

        AuthResponse response = authService.signup(request);

        log.info("User signup completed successfully");

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Authenticate user",
            description = "Authenticates a user using login credentials and returns authentication details."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody @Valid LoginRequest request
    ) {
        log.debug("Processing user login request");

        AuthResponse response = authService.login(request);

        log.info("User authentication completed successfully");

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get current user profile",
            description = "Retrieves the profile information of the currently authenticated user.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User profile retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getProfile(
            @AuthenticationPrincipal User authenticatedUser
    ) {
        UUID userId = authenticatedUser.getId();

        log.debug("Fetching profile for authenticated user: {}", userId);

        UserProfileResponse response = userService.getProfile(userId);

        log.debug("User profile retrieved successfully for user: {}", userId);

        return ResponseEntity.ok(response);
    }
}
