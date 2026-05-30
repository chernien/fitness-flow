package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.ActivitySensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivitySensorDataRepository extends JpaRepository<ActivitySensorData, Long> {
    List<ActivitySensorData> findByActivityIdOrderByRecordedAt(Long activityId);
}
