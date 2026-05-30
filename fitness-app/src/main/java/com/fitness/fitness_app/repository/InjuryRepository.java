package com.fitness.fitness_app.repository;

import com.fitness.fitness_app.entity.Injury;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InjuryRepository extends JpaRepository<Injury, Long> {
    List<Injury> findByUserIdOrderByInjuryDateDesc(Long userId);
    List<Injury> findByUserIdAndResolved(Long userId, Boolean resolved);
}
