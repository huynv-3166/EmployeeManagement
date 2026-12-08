package com.example.employee_management.department;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.employee_management.reporting.DepartmentEmployeeCount;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {

    @Query("""
            SELECT new com.example.employee_management.reporting.DepartmentEmployeeCount(
                d.id, d.name, COUNT(e.id)
            )
            FROM Department d
            LEFT JOIN Employee e ON e.department = d
            GROUP BY d.id, d.name
            ORDER BY d.id
            """)
    List<DepartmentEmployeeCount> countEmployeesByDepartment();
}
