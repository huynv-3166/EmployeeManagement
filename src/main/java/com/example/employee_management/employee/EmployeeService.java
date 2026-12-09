package com.example.employee_management.employee;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.employee_management.common.UtilityService;
import com.example.employee_management.department.Department;
import com.example.employee_management.department.DepartmentRepository;

@Service
public class EmployeeService {

    private static final Logger log
            = LoggerFactory.getLogger(EmployeeService.class);
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final UtilityService utilityService;

    public EmployeeService(EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            UtilityService utilityService) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.utilityService = utilityService;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Cacheable("employeeCount")
    public long countEmployees() {
        return employeeRepository.count();
    }

    public Employee addEmployee(EmployeeRequest request, Long departmentId) {
        Employee employee = new Employee();

        employee.setName(utilityService.formatEmployeeName(request.name()));
        employee.setEmail(request.email());
        employee.setDepartment(findDepartment(departmentId));

        Employee savedEmployee = employeeRepository.save(employee);

        log.info("Employee created with id={}", savedEmployee.getId());

        return savedEmployee;
    }

    public Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found"));
    }

    public Employee updateEmployee(Long id, EmployeeRequest request, Long departmentId) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found"));

        employee.setName(utilityService.formatEmployeeName(request.name()));
        employee.setEmail(request.email());
        employee.setDepartment(findDepartment(departmentId));

        Employee savedEmployee = employeeRepository.save(employee);

        log.info("Employee updated with id={}", savedEmployee.getId());

        return savedEmployee;
    }

    public List<Employee> findByName(String name) {
        return employeeRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Employee> findByDepartment(Long departmentId) {
        return employeeRepository.findByDepartment_Id(departmentId);
    }

    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found"));

        employeeRepository.delete(employee);

        log.info("Employee deleted with id={}", id);
    }

    private Department findDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found"));
    }
}
