package com.example.employee_management.reporting;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.example.employee_management.department.Department;

public interface ReportingRepository
        extends Repository<Department, Long> {

    @Query("""
            SELECT d.id, d.name, COUNT(e.id)
            FROM Department d
            LEFT JOIN Employee e ON e.department = d
            GROUP BY d.id, d.name
            ORDER BY d.id
            """)
    List<DepartmentEmployeeCount> countEmployeesByDepartment();
}
