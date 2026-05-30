package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.Goal;
import com.fitness.fitness_app.entity.enums.GoalStatus;
import com.fitness.fitness_app.entity.enums.GoalType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Goal> findByUserIdAndStatus(Long userId, GoalStatus status);
    List<Goal> findByUserIdAndType(Long userId, GoalType type);
    long countByUserIdAndStatus(Long userId, GoalStatus status);
}
