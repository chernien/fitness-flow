package com.fitness.fitness_app.service;

import com.fitness.fitness_app.dto.response.PerformanceStatsResponse;
import com.fitness.fitness_app.entity.Activity;
import com.fitness.fitness_app.entity.enums.ActivityType;
import com.fitness.fitness_app.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ActivityRepository activityRepository;

    public PerformanceStatsResponse getStats(Long userId, String period) {
        LocalDateTime[] range = getPeriodRange(period);
        LocalDateTime start = range[0];
        LocalDateTime end = range[1];

        List<Activity> activities = activityRepository
                .findByUserIdAndActivityDateBetweenOrderByActivityDateDesc(userId, start, end);

        Map<String, Long> byType = activities.stream()
                .collect(Collectors.groupingBy(a -> a.getType().name(), Collectors.counting()));

        Map<String, Double> distByType = activities.stream()
                .filter(a -> a.getDistanceKm() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getType().name(),
                        Collectors.summingDouble(Activity::getDistanceKm)));

        double avgSpeed = activities.stream()
                .filter(a -> a.getAverageSpeedKmh() != null)
                .mapToDouble(Activity::getAverageSpeedKmh)
                .average().orElse(0);

        double avgHr = activities.stream()
                .filter(a -> a.getAverageHeartRate() != null)
                .mapToDouble(Activity::getAverageHeartRate)
                .average().orElse(0);

        Integer totalCalories = activityRepository.sumCaloriesByUserAndPeriod(userId, start, end);
        Double totalDistance = activityRepository.sumDistanceByUserAndPeriod(userId, start, end);
        Integer totalDuration = activityRepository.sumDurationByUserAndPeriod(userId, start, end);

        return PerformanceStatsResponse.builder()
                .totalActivities((long) activities.size())
                .totalDistanceKm(totalDistance != null ? totalDistance : 0)
                .totalCaloriesBurned(totalCalories != null ? totalCalories : 0)
                .totalDurationMinutes(totalDuration != null ? totalDuration : 0)
                .averageSpeedKmh(Math.round(avgSpeed * 100.0) / 100.0)
                .averageHeartRate((int) avgHr)
                .period(period)
                .activitiesByType(byType)
                .distanceByType(distByType)
                .build();
    }

    public PerformanceStatsResponse compare(Long userId, String period1, String period2) {
        // Returns stats for period1 — front-end calls twice and compares
        return getStats(userId, period1);
    }

    private LocalDateTime[] getPeriodRange(String period) {
        LocalDateTime now = LocalDateTime.now();
        return switch (period != null ? period.toLowerCase() : "week") {
            case "month" -> new LocalDateTime[]{
                    now.with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0),
                    now.with(TemporalAdjusters.lastDayOfMonth()).withHour(23).withMinute(59).withSecond(59)};
            case "year" -> new LocalDateTime[]{
                    now.with(TemporalAdjusters.firstDayOfYear()).withHour(0).withMinute(0).withSecond(0),
                    now.with(TemporalAdjusters.lastDayOfYear()).withHour(23).withMinute(59).withSecond(59)};
            default -> new LocalDateTime[]{
                    now.minusDays(7).withHour(0).withMinute(0).withSecond(0),
                    now};
        };
    }
}
