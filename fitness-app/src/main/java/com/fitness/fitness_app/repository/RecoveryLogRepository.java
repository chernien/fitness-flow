package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.RecoveryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecoveryLogRepository extends JpaRepository<RecoveryLog, Long> {
    List<RecoveryLog> findByUserIdOrderByLogDateDesc(Long userId);
    Optional<RecoveryLog> findByUserIdAndLogDate(Long userId, LocalDate date);
    List<RecoveryLog> findByUserIdAndLogDateBetweenOrderByLogDateDesc(Long userId, LocalDate start, LocalDate end);
}
