package com.fitness.fitness_app.service;

import com.fitness.fitness_app.entity.Report;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.enums.GoalStatus;
import com.fitness.fitness_app.repository.ActivityRepository;
import com.fitness.fitness_app.repository.GoalRepository;
import com.fitness.fitness_app.repository.ReportRepository;
import com.fitness.fitness_app.repository.UserRepository;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final ActivityRepository activityRepository;
    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    public Report generateWeeklyReport(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        return generateReport(userId, "WEEKLY", start, today);
    }

    public Report generateMonthlyReport(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate end = today.with(TemporalAdjusters.lastDayOfMonth());
        return generateReport(userId, "MONTHLY", start, end);
    }

    private Report generateReport(Long userId, String type, LocalDate start, LocalDate end) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDateTime startDt = start.atStartOfDay();
        LocalDateTime endDt = end.atTime(23, 59, 59);

        Integer totalCalories = activityRepository.sumCaloriesByUserAndPeriod(userId, startDt, endDt);
        Double totalDistance = activityRepository.sumDistanceByUserAndPeriod(userId, startDt, endDt);
        Long totalActivities = activityRepository.countByUserAndPeriod(userId, startDt, endDt);
        Integer totalDuration = activityRepository.sumDurationByUserAndPeriod(userId, startDt, endDt);
        long goalsCompleted = goalRepository.countByUserIdAndStatus(userId, GoalStatus.COMPLETED);

        String summary = String.format(
                "{\"period\":\"%s\",\"start\":\"%s\",\"end\":\"%s\",\"activities\":%d,\"calories\":%d,\"distance\":%.2f,\"duration\":%d,\"goalsCompleted\":%d}",
                type, start, end,
                totalActivities != null ? totalActivities : 0,
                totalCalories != null ? totalCalories : 0,
                totalDistance != null ? totalDistance : 0.0,
                totalDuration != null ? totalDuration : 0,
                goalsCompleted);

        Report report = Report.builder()
                .user(user)
                .reportType(type)
                .period(type.equals("WEEKLY") ? "Cette semaine" : "Ce mois")
                .startDate(start)
                .endDate(end)
                .summaryData(summary)
                .totalActivities(totalActivities != null ? Math.toIntExact(totalActivities) : 0)
                .totalDistanceKm(totalDistance != null ? totalDistance : 0.0)
                .totalCaloriesBurned(totalCalories != null ? totalCalories : 0)
                .totalDurationMinutes(totalDuration != null ? totalDuration : 0)
                .goalsCompleted((int) goalsCompleted)
                .build();

        return reportRepository.save(report);
    }

    public List<Report> getUserReports(Long userId) {
        return reportRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public String exportToCsv(Long userId) {
        List<Report> reports = reportRepository.findByUserIdOrderByCreatedAtDesc(userId);

        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            writer.writeNext(new String[]{"Type", "Période", "Début", "Fin",
                    "Activités", "Distance (km)", "Calories", "Durée (min)", "Objectifs complétés"});

            for (Report r : reports) {
                writer.writeNext(new String[]{
                        r.getReportType(),
                        r.getPeriod(),
                        r.getStartDate().toString(),
                        r.getEndDate().toString(),
                        String.valueOf(r.getTotalActivities()),
                        String.valueOf(r.getTotalDistanceKm()),
                        String.valueOf(r.getTotalCaloriesBurned()),
                        String.valueOf(r.getTotalDurationMinutes()),
                        String.valueOf(r.getGoalsCompleted())
                });
            }
        } catch (Exception e) {
            throw new RuntimeException("CSV export failed", e);
        }

        return sw.toString();
    }
}
