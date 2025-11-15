package com.example.workinsights.repository;

import com.example.workinsights.entity.PerformancePrediction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerformancePredictionRepository extends JpaRepository<PerformancePrediction, Long> {
}