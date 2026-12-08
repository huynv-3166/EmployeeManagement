package com.example.employee_management.reporting;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportingPageController {

    private final ReportingService reportingService;

    public ReportingPageController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/employees/statistics")
    public String showStatistics(Model model) {
        EmployeeStatistics statistics
                = reportingService.getEmployeeStatistics();

        model.addAttribute("statistics", statistics);

        return "employees/statistics";
    }
}
