package com.example.workinsights.dto;

import java.math.BigDecimal;

public class EmployeePredictionDTO {

    private Long id;
    private String name;
    private BigDecimal performanceScore;
    private String riskLevel;

    public EmployeePredictionDTO(Long id, String name,
                                 BigDecimal performanceScore, String riskLevel) {
        this.id = id;
        this.name = name;
        this.performanceScore = performanceScore;
        this.riskLevel = riskLevel;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPerformanceScore() { return performanceScore; }
    public String getRiskLevel() { return riskLevel; }
}