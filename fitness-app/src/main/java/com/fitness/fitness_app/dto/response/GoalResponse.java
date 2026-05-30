package com.fitness.fitness_app.dto.response;

import com.fitness.fitness_app.entity.Goal;
import com.fitness.fitness_app.entity.enums.GoalStatus;
import com.fitness.fitness_app.entity.enums.GoalType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class GoalResponse {
    private Long id;
    private Long userId;
    private GoalType type;
    private String title;
    private String description;
    private Double targetValue;
    private Double currentValue;
    private String unit;
    private LocalDate startDate;
    private LocalDate endDate;
    private GoalStatus status;
    private Double progressPercent;
    private LocalDateTime createdAt;

    public static GoalResponse from(Goal g) {
        double progress = 0;
        if (g.getTargetValue() != null && g.getTargetValue() > 0 && g.getCurrentValue() != null) {
            progress = Math.min(100.0, (g.getCurrentValue() / g.getTargetValue()) * 100);
        }
        return GoalResponse.builder()
                .id(g.getId())
                .userId(g.getUser().getId())
                .type(g.getType())
                .title(g.getTitle())
                .description(g.getDescription())
                .targetValue(g.getTargetValue())
                .currentValue(g.getCurrentValue())
                .unit(g.getUnit())
                .startDate(g.getStartDate())
                .endDate(g.getEndDate())
                .status(g.getStatus())
                .progressPercent(progress)
                .createdAt(g.getCreatedAt())
                .build();
    }
}
