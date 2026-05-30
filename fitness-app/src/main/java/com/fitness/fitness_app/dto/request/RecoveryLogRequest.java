package com.fitness.fitness_app.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class RecoveryLogRequest {
    private LocalDate logDate;
    private Double sleepHours;
    private Integer restingHeartRate;
    private Integer stressLevel;
    private Integer fatigueLevel;
    private Integer hydrationLiters;
    private Boolean stretchingDone;
    private String notes;
}
