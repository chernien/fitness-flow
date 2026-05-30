package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.Challenge;
import com.fitness.fitness_app.entity.enums.ChallengeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, Long> {
    List<Challenge> findByStatus(ChallengeStatus status);
    List<Challenge> findByCreatorId(Long creatorId);
    List<Challenge> findByStatusOrderByStartDateAsc(ChallengeStatus status);
}
