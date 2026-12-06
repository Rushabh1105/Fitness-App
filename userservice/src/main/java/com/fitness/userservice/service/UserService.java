package com.fitness.userservice.service;


import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.model.User;
import com.fitness.userservice.model.UserRole;
import com.fitness.userservice.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;

@Service
@AllArgsConstructor
@Slf4j
public class UserService {

    private UserRepository userRepository;

    public UserResponse registerUser(RegisterRequest request) {

        if(userRepository.existsByEmail(request.getEmail())) {
           User existingUser = userRepository.findByEmail(request.getEmail());
           return UserResponse.builder()
                   .id(existingUser.getId())
                   .email(existingUser.getEmail())
                   .keyCloakId(existingUser.getKeyCloakId())
                   .firstName(existingUser.getFirstName())
                   .lastName(existingUser.getLastName())
                   .createdAt(existingUser.getCreatedAt())
                   .updatedAt(existingUser.getUpdatedAt())
                   .build();
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(request.getPassword())
                .keyCloakId(request.getKeyCloakId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(UserRole.USER)
                .build();

        User savedUser = userRepository.save(user);
        return UserResponse.builder()
                .id(savedUser.getId())
                .email(savedUser.getEmail())
                .keyCloakId(savedUser.getKeyCloakId())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .createdAt(savedUser.getCreatedAt())
                .updatedAt(savedUser.getUpdatedAt())
                .build();
    }

    public UserResponse getUserProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public Boolean existByUserId(String userId) {
        log.info("Calling the user validation API for the userId: {}", userId);
        return userRepository.existsById(userId);
    }

    public Boolean existByKeycloakId(String userId) {
        return userRepository.existsByKeyCloakId(userId);
    }
}
