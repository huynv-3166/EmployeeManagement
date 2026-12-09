package com.example.employee_management.employee;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.employee_management.department.DepartmentRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/employees")
public class EmployeePageController {

    private final EmployeeService employeeService;
    private final DepartmentRepository departmentRepository;

    public EmployeePageController(EmployeeService employeeService,
            DepartmentRepository departmentRepository) {
        this.employeeService = employeeService;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employees/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("employee", new EmployeeRequest("", ""));
        model.addAttribute("departments", departmentRepository.findAll());
        return "employees/add";
    }

    @PostMapping("/add")
    public String addEmployee(
            @Valid @ModelAttribute("employee") EmployeeRequest request,
            BindingResult bindingResult,
            @RequestParam("departmentId") Long departmentId,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return "employees/add";
        }

        employeeService.addEmployee(request, departmentId);
        return "redirect:/employees/list";
    }

    @GetMapping("/find")
    public String search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long departmentId,
            Model model) {

        List<Employee> employees;

        if (name != null && !name.isBlank()) {
            employees = employeeService.findByName(name.trim());
        } else if (departmentId != null) {
            employees = employeeService.findByDepartment(departmentId);
        } else {
            employees = employeeService.getAllEmployees();
        }

        model.addAttribute("employees", employees);
        model.addAttribute("departments", departmentRepository.findAll());

        return "employees/find";
    }
}
