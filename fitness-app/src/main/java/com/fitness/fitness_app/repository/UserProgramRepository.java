package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.UserProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProgramRepository extends JpaRepository<UserProgram, Long> {
    List<UserProgram> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<UserProgram> findByUserIdAndActive(Long userId, Boolean active);
    Optional<UserProgram> findByUserIdAndProgramId(Long userId, Long programId);
}
