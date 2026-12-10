package com.example.employee_management.reporting;

import org.springframework.stereotype.Service;

import com.example.employee_management.employee.EmployeeService;

@Service
public class ReportingService {

    private final EmployeeService employeeService;
    private final ReportingRepository reportingRepository;

    public ReportingService(EmployeeService employeeService,
            ReportingRepository reportingRepository) {
        this.employeeService = employeeService;
        this.reportingRepository = reportingRepository;
    }

    public EmployeeStatistics getEmployeeStatistics() {
        long totalEmployees = employeeService.countEmployees();

        var departments = reportingRepository.countEmployeesByDepartment();

        return new EmployeeStatistics(totalEmployees, departments);
    }
}
