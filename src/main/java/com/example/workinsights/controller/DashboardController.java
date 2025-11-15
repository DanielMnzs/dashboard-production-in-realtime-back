package com.example.workinsights.controller;

import com.example.workinsights.dto.DashboardSummaryDTO;
import com.example.workinsights.dto.EmployeePredictionDTO;
import com.example.workinsights.entity.Employee;
import com.example.workinsights.entity.PerformancePrediction;
import com.example.workinsights.repository.EmployeeRepository;
import com.example.workinsights.service.PerformancePredictionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:3000") // libera pro React local
public class DashboardController {

    private final PerformancePredictionService predictionService;
    private final EmployeeRepository employeeRepository;

    public DashboardController(PerformancePredictionService predictionService,
                               EmployeeRepository employeeRepository) {
        this.predictionService = predictionService;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping("/summary")
    public DashboardSummaryDTO getSummary() {
        List<Employee> employees = employeeRepository.findAll();

        List<EmployeePredictionDTO> predictions = employees.stream()
                .map(emp -> {
                    PerformancePrediction p = predictionService.predictForEmployee(emp.getId());
                    return new EmployeePredictionDTO(
                            emp.getId(),
                            emp.getName(),
                            p.getPredictedPerformanceScore(),
                            p.getRiskLevel()
                    );
                })
                .toList();

        return new DashboardSummaryDTO(predictions);
    }
}