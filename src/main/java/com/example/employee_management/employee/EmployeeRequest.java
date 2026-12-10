package com.example.employee_management.employee;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmployeeRequest(
        @NotBlank(message = "{employee.name.required}")
        String name,
        @NotBlank(message = "{employee.email.required}")
        @Email(message = "{employee.email.invalid}")
        String email
        ) {

}
