package com.example.employee_management.department;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequest(
        @NotBlank(message = "{department.name.required}")
        String name
        ) {

}
