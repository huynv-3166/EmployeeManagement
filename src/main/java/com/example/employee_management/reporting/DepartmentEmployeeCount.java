package com.example.employee_management.reporting;

public record DepartmentEmployeeCount(
        Long departmentId,
        String departmentName,
        Long employeeCount
        ) {

}
