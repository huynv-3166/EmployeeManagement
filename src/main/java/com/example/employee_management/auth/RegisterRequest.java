package com.example.employee_management.auth;

import com.example.employee_management.user.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username must not be blank")
        @Size(max = User.MAX_USERNAME_LENGTH,
                message = "Username must not exceed 100 characters")
        String username,
        @NotBlank(message = "Password must not be blank")
        String password
        ) {

}
