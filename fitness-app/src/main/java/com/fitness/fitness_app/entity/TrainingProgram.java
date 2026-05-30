package com.fitness.fitness_app.entity;

import com.fitness.fitness_app.entity.enums.DifficultyLevel;
import com.fitness.fitness_app.entity.enums.ProgramType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "training_programs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgramType type;

    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficultyLevel;

    private Integer durationWeeks;
    private Integer sessionsPerWeek;

    @Column(columnDefinition = "TEXT")
    private String objectives;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
