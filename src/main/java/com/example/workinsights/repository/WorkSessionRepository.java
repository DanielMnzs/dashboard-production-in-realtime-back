package com.example.workinsights.repository;

import com.example.workinsights.entity.WorkSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkSessionRepository extends JpaRepository<WorkSession, Long> {

    @Query("""
        SELECT ws
        FROM WorkSession ws
        WHERE ws.employee.id = :employeeId
          AND ws.startTime >= :from
          AND ws.startTime < :to
        """)
    List<WorkSession> findByEmployeeAndPeriod(
            @Param("employeeId") Long employeeId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}