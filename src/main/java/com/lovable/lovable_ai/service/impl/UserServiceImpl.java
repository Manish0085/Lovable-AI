
package com.lovable.lovable_ai.service.impl;

import com.lovable.lovable_ai.dto.auth.UserProfileResponse;
import com.lovable.lovable_ai.entity.User;
import com.lovable.lovable_ai.exception.ResourceNotFoundException;
import com.lovable.lovable_ai.mapper.UserMapper;
import com.lovable.lovable_ai.repository.UserRepository;
import com.lovable.lovable_ai.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Handles user profile operations and Spring Security user lookup.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class UserServiceImpl implements UserService, UserDetailsService {

    UserRepository userRepository;
    UserMapper userMapper;

    /**
     * Retrieves a user's public profile.
     *
     * @param userId user identifier
     * @return user profile response
     */
    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {

        log.debug("Fetching user profile. User ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User",
                        userId.toString()
                ));

        log.debug("User profile retrieved successfully. User ID: {}", userId);

        return userMapper.toUserProfileResponse(user);
    }

    /**
     * Loads a user by username for Spring Security authentication.
     *
     * @param username username used for authentication
     * @return authenticated user details
     * @throws UsernameNotFoundException if no matching user exists
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        log.debug("Loading user details for authentication");

        return userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.debug("Authentication lookup did not find a matching user");

                    return new UsernameNotFoundException(
                            "Invalid username or password"
                    );
                });
    }
}
