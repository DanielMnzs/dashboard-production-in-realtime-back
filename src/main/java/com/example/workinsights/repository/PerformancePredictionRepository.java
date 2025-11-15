package com.example.workinsights.repository;

import com.example.workinsights.entity.PerformancePrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface PerformancePredictionRepository extends JpaRepository<PerformancePrediction, Long> {
    Optional<PerformancePrediction> findByEmployeeIdAndReferenceDate(Long employeeId, LocalDate referenceDate);
}