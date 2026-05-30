package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.TrainingProgram;
import com.fitness.fitness_app.entity.enums.DifficultyLevel;
import com.fitness.fitness_app.entity.enums.ProgramType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingProgramRepository extends JpaRepository<TrainingProgram, Long> {
    List<TrainingProgram> findByType(ProgramType type);
    List<TrainingProgram> findByDifficultyLevel(DifficultyLevel level);
    List<TrainingProgram> findByTypeAndDifficultyLevel(ProgramType type, DifficultyLevel level);
}
