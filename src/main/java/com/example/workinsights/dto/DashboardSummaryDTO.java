package com.example.workinsights.dto;

import java.util.List;

public class DashboardSummaryDTO {

    private List<EmployeePredictionDTO> employees;

    public DashboardSummaryDTO(List<EmployeePredictionDTO> employees) {
        this.employees = employees;
    }

    public List<EmployeePredictionDTO> getEmployees() {
        return employees;
    }
}