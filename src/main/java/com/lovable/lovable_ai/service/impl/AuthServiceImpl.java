
package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.dto.auth.AuthResponse;
import com.lovable.lovable_ai.dto.auth.LoginRequest;
import com.lovable.lovable_ai.dto.auth.SignupRequest;
import com.lovable.lovable_ai.entity.User;
import com.lovable.lovable_ai.exception.BadRequestException;
import com.lovable.lovable_ai.mapper.UserMapper;
import com.lovable.lovable_ai.repository.UserRepository;
import com.lovable.lovable_ai.security.AuthUtil;
import com.lovable.lovable_ai.service.AuthService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles user authentication and registration operations.
 *
 * Responsible for user registration, password encryption,
 * credential verification, and JWT access token generation.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Slf4j
public class AuthServiceImpl implements AuthService {

    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    AuthUtil authUtil;
    AuthenticationManager authenticationManager;

    /**
     * Registers a new user and generates an access token.
     *
     * @param request signup details
     * @return authentication response containing JWT and user profile
     */
    @Override
    @Transactional
    public AuthResponse signup(SignupRequest request) {

        log.info("User registration process initiated");

        userRepository.findByUsername(request.username())
                .ifPresent(user -> {
                    log.warn("User registration rejected: username already exists");
                    throw new BadRequestException(
                            "An account with this username already exists"
                    );
                });

        User user = userMapper.toEntityFromSignupRequest(request);

        // Always encode passwords before storing them.
        user.setPassword(passwordEncoder.encode(request.password()));

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            // Handles concurrent registration attempts when the
            // database enforces a unique constraint on username.
            log.warn("User registration rejected due to a uniqueness constraint");

            throw new BadRequestException(
                    "An account with this username already exists"
            );
        }

        String token = authUtil.generateAccessToken(user);

        log.info(
                "User registration completed successfully. User ID: {}",
                user.getId()
        );

        return new AuthResponse(
                token,
                userMapper.toUserProfileResponse(user)
        );
    }

    /**
     * Authenticates an existing user and generates an access token.
     *
     * @param request login credentials
     * @return authentication response containing JWT and user profile
     */
    @Override
    public AuthResponse login(LoginRequest request) {

        log.debug("User authentication process initiated");

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        if (!(authentication.getPrincipal() instanceof User user)) {
            log.error("Authentication provider returned an unexpected principal type");

            throw new IllegalStateException(
                    "Unexpected authenticated principal type"
            );
        }

        String token = authUtil.generateAccessToken(user);

        log.info(
                "User authenticated successfully. User ID: {}",
                user.getId()
        );

        return new AuthResponse(
                token,
                userMapper.toUserProfileResponse(user)
        );
    }
}
