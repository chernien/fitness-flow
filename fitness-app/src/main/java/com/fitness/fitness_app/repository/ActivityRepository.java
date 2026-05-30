package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.Activity;
import com.fitness.fitness_app.entity.enums.ActivityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByUserIdOrderByActivityDateDesc(Long userId);

    List<Activity> findByUserIdAndTypeOrderByActivityDateDesc(Long userId, ActivityType type);

    List<Activity> findByUserIdAndActivityDateBetweenOrderByActivityDateDesc(
            Long userId, LocalDateTime start, LocalDateTime end);

    List<Activity> findByUserIdAndTypeAndActivityDateBetweenOrderByActivityDateDesc(
            Long userId, ActivityType type, LocalDateTime start, LocalDateTime end);

    @Query("SELECT SUM(a.caloriesBurned) FROM Activity a WHERE a.user.id = :userId AND a.activityDate BETWEEN :start AND :end")
    Integer sumCaloriesByUserAndPeriod(@Param("userId") Long userId,
                                       @Param("start") LocalDateTime start,
                                       @Param("end") LocalDateTime end);

    @Query("SELECT SUM(a.distanceKm) FROM Activity a WHERE a.user.id = :userId AND a.activityDate BETWEEN :start AND :end")
    Double sumDistanceByUserAndPeriod(@Param("userId") Long userId,
                                      @Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(a) FROM Activity a WHERE a.user.id = :userId AND a.activityDate BETWEEN :start AND :end")
    Long countByUserAndPeriod(@Param("userId") Long userId,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end);

    @Query("SELECT SUM(a.durationMinutes) FROM Activity a WHERE a.user.id = :userId AND a.activityDate BETWEEN :start AND :end")
    Integer sumDurationByUserAndPeriod(@Param("userId") Long userId,
                                       @Param("start") LocalDateTime start,
                                       @Param("end") LocalDateTime end);
}
