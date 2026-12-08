package com.example.employee_management.reporting;

import java.util.List;

public record EmployeeStatistics(
        long totalEmployees,
        List<DepartmentEmployeeCount> departments
        ) {

}
