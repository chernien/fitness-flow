package com.fitness.fitness_app.dto.request;

import lombok.Data;

/**
 * Données envoyées par le front pour estimer les calories.
 * Le sexe, l'âge, la taille et le poids sont récupérés
 * automatiquement depuis le profil de l'utilisateur connecté.
 */
@Data
public class CaloriePredictionRequest {
    private Integer durationMinutes;
    private Integer averageHeartRate;
}
