package com.fitness.gateway.user;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must have atleast 6 characters")
    private String password;

    private String keyCloakId;

    private String firstName;
    private String lastName;

    @Builder
    public RegisterRequest(String email, String password, String keyCloakId, String firstName, String lastName) {
        this.email = email;
        this.password = password;
        this.keyCloakId = keyCloakId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

}
