package com.example.employee_management.reporting;

import org.springframework.stereotype.Service;

import com.example.employee_management.department.DepartmentRepository;
import com.example.employee_management.employee.EmployeeService;

@Service
public class ReportingService {

    private final EmployeeService employeeService;
    private final DepartmentRepository departmentRepository;

    public ReportingService(EmployeeService employeeService,
            DepartmentRepository departmentRepository) {
        this.employeeService = employeeService;
        this.departmentRepository = departmentRepository;
    }

    public EmployeeStatistics getEmployeeStatistics() {
        long totalEmployees = employeeService.countEmployees();

        var departments = departmentRepository.countEmployeesByDepartment();

        return new EmployeeStatistics(totalEmployees, departments);
    }
}
