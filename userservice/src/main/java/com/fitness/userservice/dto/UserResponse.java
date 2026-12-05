package com.fitness.userservice.dto;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)

    private String id;
    private String email;
    private String keyCloakId;
    private String password;
    private String firstName;
    private String lastName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
