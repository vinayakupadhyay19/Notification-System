package com.userservice.service;

import com.common.enums.NotificationType;
import com.userservice.client.NotificationFeignClient;
import com.userservice.dto.CreateUserRequest;
import com.userservice.dto.NotificationRequest;
import com.userservice.model.User;
import com.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * LLD Pattern: Service Layer + Dependency Injection
 * Orchestrates user creation and triggers notifications.
 * Uses @RequiredArgsConstructor for constructor injection (clean DI pattern).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final NotificationFeignClient notificationFeignClient;

    @Override
    @Transactional
    public User createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("User with email already exists: " + request.getEmail());
        }

        // Build and persist user
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User created with ID: {}", savedUser.getId());

        // Trigger welcome notification via Feign Client
        triggerWelcomeNotification(savedUser);

        return savedUser;
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * LLD Pattern: Single Responsibility - notification triggering isolated here.
     */
    private void triggerWelcomeNotification(User user) {
        try {
            NotificationRequest notificationRequest = NotificationRequest.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .phoneNumber(user.getPhoneNumber())
                    .subject("Welcome to Our Platform!")
                    .message("Hello " + user.getName() + ", welcome aboard! We're glad to have you.")
                    .type(NotificationType.EMAIL)
                    .build();

            notificationFeignClient.sendNotification(notificationRequest);
            log.info("Notification triggered for user: {}", user.getId());
        } catch (Exception e) {
            // Notification failure should NOT roll back user creation
            log.error("Failed to trigger notification for user {}: {}", user.getId(), e.getMessage());
        }
    }
}
