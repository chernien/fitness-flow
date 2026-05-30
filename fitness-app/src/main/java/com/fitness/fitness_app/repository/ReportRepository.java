package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Report> findByUserIdAndReportType(Long userId, String reportType);
    List<Report> findByUserIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(
            Long userId, LocalDate startDate, LocalDate endDate);
}
