package com.example.employee_management.auth;

import com.example.employee_management.user.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "{auth.username.required}")
        @Size(max = User.MAX_USERNAME_LENGTH,
                message = "{auth.username.too-long}")
        String username,
        @NotBlank(message = "{auth.password.required}")
        String password
        ) {

}
