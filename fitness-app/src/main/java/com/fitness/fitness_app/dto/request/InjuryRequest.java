package com.fitness.fitness_app.dto.request;

import com.fitness.fitness_app.entity.enums.InjurySeverity;
import lombok.Data;

import java.time.LocalDate;

@Data
public class InjuryRequest {
    private String bodyPart;
    private String description;
    private InjurySeverity severity;
    private LocalDate injuryDate;
    private String treatment;
}
