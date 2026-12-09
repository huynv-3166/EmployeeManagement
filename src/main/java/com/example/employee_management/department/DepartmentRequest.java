package com.example.employee_management.department;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequest(
        @NotBlank(message = "Department name must not be blank")
        String name
        ) {

}
