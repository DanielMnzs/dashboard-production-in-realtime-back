package com.example.workinsights.service;

import com.example.workinsights.entity.Employee;
import com.example.workinsights.entity.PerformancePrediction;
import com.example.workinsights.entity.WorkSession;
import com.example.workinsights.repository.EmployeeRepository;
import com.example.workinsights.repository.PerformancePredictionRepository;
import com.example.workinsights.repository.WorkSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- ADICIONADO

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PerformancePredictionService {

    private final WorkSessionRepository workSessionRepository;
    private final PerformancePredictionRepository predictionRepository;
    private final EmployeeRepository employeeRepository;

    public PerformancePredictionService(WorkSessionRepository workSessionRepository,
                                        PerformancePredictionRepository predictionRepository,
                                        EmployeeRepository employeeRepository) {
        this.workSessionRepository = workSessionRepository;
        this.predictionRepository = predictionRepository;
        this.employeeRepository = employeeRepository;
    }

    // ADICIONADO PARA CORRIGIR O ERRO 'Employee not found'
    @Transactional
    public PerformancePrediction predictForEmployee(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + employeeId));

        LocalDate today = LocalDate.now();
        LocalDateTime from = today.minusDays(7).atStartOfDay();
        LocalDateTime to = today.plusDays(1).atStartOfDay();

        List<WorkSession> sessions =
                workSessionRepository.findByEmployeeAndPeriod(employeeId, from, to);

        if (sessions.isEmpty()) {
            return savePrediction(employee, today, 50.0, "MÉDIO", "v0.1-base");
        }

        double totalHours = sessions.stream()
                .mapToDouble(ws -> {
                    LocalDateTime start = ws.getStartTime();
                    LocalDateTime end = ws.getEndTime();
                    if (start == null || end == null) return 0.0;
                    return Duration.between(start, end).toMinutes() / 60.0;
                })
                .sum();

        int totalItems = sessions.stream()
                .mapToInt(ws -> Optional.ofNullable(ws.getItemsProcessed()).orElse(0))
                .sum();

        int totalErrors = sessions.stream()
                .mapToInt(ws -> Optional.ofNullable(ws.getErrors()).orElse(0))
                .sum();

        // **** CORREÇÃO DO ERRO DE DIGITAÇÃO (fs -> ws) ****
        int totalOvertime = sessions.stream()
                .mapToInt(ws -> Optional.ofNullable(ws.getOvertimeMinutes()).orElse(0))
                .sum();

        double productivity = totalItems / Math.max(totalHours, 0.1);     // itens/hora
        double errorRate = (double) totalErrors / Math.max(totalItems, 1);

        double score = 60.0;

        if (productivity > 200) score += 20;
        else if (productivity > 150) score += 10;
        else if (productivity < 100) score -= 10;

        if (errorRate > 0.05) score -= 10;
        if (errorRate > 0.1) score -= 20;

        if (totalOvertime > 300) score -= 10;

        if (score > 100) score = 100;
        if (score < 0) score = 0;

        String risk;
        if (score >= 75) risk = "BAIXO";
        else if (score >= 50) risk = "MÉDIO";
        else risk = "ALTO";

        return savePrediction(employee, today, score, risk, "v0.1-base");
    }

    // MÉTODO 'savePrediction' CORRIGIDO (LÓGICA DE UPSERT)
    private PerformancePrediction savePrediction(Employee employee, LocalDate date,
                                                 double score, String risk, String modelVersion) {

        // 1. Tenta encontrar uma predição que JÁ EXISTA para hoje
        Optional<PerformancePrediction> existingOpt =
                predictionRepository.findByEmployeeIdAndReferenceDate(employee.getId(), date);

        PerformancePrediction prediction;

        if (existingOpt.isPresent()) {
            // 2. SE EXISTE: Pega ela para atualizar
            prediction = existingOpt.get();
        } else {
            // 3. SE NÃO EXISTE: Cria uma nova
            prediction = new PerformancePrediction();
            prediction.setEmployee(employee);
            prediction.setReferenceDate(date);
        }

        // 4. ATUALIZA os dados com o novo cálculo
        prediction.setPredictedPerformanceScore(BigDecimal.valueOf(score));
        prediction.setRiskLevel(risk);
        prediction.setModelVersion(modelVersion);

        // 5. Salva (UPDATE ou INSERT)
        return predictionRepository.save(prediction);
    }
}