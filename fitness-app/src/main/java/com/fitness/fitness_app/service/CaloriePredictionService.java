package com.fitness.fitness_app.service;

import com.fitness.fitness_app.dto.request.CaloriePredictionRequest;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.enums.Gender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.Period;
import java.util.Map;

/**
 * Fait le pont entre Spring Boot et le service IA Python (FastAPI).
 * Il prépare les 6 features, appelle /predict, et renvoie les calories.
 */
@Service
public class CaloriePredictionService {

    private final RestClient restClient;

    // L'URL du service Python (par défaut http://localhost:8000).
    // Modifiable via la propriété ai.service.url dans application.properties.
    public CaloriePredictionService(
            @Value("${ai.service.url:http://localhost:8000}") String aiServiceUrl) {
        this.restClient = RestClient.create(aiServiceUrl);
    }

    public double predict(User user, CaloriePredictionRequest request) {
        // 1) Vérifier que le profil est complet
        if (user.getDateOfBirth() == null || user.getHeight() == null
                || user.getWeight() == null || user.getGender() == null) {
            throw new IllegalStateException(
                    "Profil incomplet : renseignez votre date de naissance, sexe, taille et poids dans votre profil.");
        }
        if (request.getDurationMinutes() == null || request.getAverageHeartRate() == null) {
            throw new IllegalStateException(
                    "La durée et la fréquence cardiaque moyenne sont nécessaires pour l'estimation.");
        }

        // 2) Calculer l'âge depuis la date de naissance + encoder le sexe (0 = homme, 1 = femme)
        int age = Period.between(user.getDateOfBirth(), LocalDate.now()).getYears();
        int gender = (user.getGender() == Gender.FEMALE) ? 1 : 0;

        // 3) Construire le corps JSON attendu par le service Python
        Map<String, Object> body = Map.of(
                "gender", gender,
                "age", age,
                "height", user.getHeight(),
                "weight", user.getWeight(),
                "duration", request.getDurationMinutes(),
                "heart_rate", request.getAverageHeartRate()
        );

        // 4) Appeler le service IA et lire la réponse { "calories": ... }
        PythonResponse response = restClient.post()
                .uri("/predict")
                .body(body)
                .retrieve()
                .body(PythonResponse.class);

        if (response == null) {
            throw new IllegalStateException("Le service IA n'a pas renvoyé de réponse.");
        }
        return response.calories();
    }

    // Petit objet pour lire le JSON renvoyé par FastAPI
    private record PythonResponse(double calories) {}
}
