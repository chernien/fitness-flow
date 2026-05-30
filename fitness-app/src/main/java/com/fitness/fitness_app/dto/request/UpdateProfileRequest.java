package com.fitness.fitness_app.dto.request;

import com.fitness.fitness_app.entity.enums.Gender;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateProfileRequest {
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private Gender gender;
    private Double weight;
    private Double height;
    private String profilePicture;
}
