package com.fitness.fitness_app.service;

import com.fitness.fitness_app.dto.request.ActivityRequest;
import com.fitness.fitness_app.dto.response.ActivityResponse;
import com.fitness.fitness_app.entity.Activity;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.enums.ActivityType;
import com.fitness.fitness_app.repository.ActivityRepository;
import com.fitness.fitness_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;

    public ActivityResponse create(Long userId, ActivityRequest request) {
        User user = findUser(userId);

        Activity activity = Activity.builder()
                .user(user)
                .type(request.getType())
                .durationMinutes(request.getDurationMinutes())
                .distanceKm(request.getDistanceKm())
                .caloriesBurned(request.getCaloriesBurned())
                .averageSpeedKmh(request.getAverageSpeedKmh())
                .averageHeartRate(request.getAverageHeartRate())
                .averageCadence(request.getAverageCadence())
                .notes(request.getNotes())
                .activityDate(request.getActivityDate() != null ? request.getActivityDate() : LocalDateTime.now())
                .fromSensor(request.getFromSensor() != null ? request.getFromSensor() : false)
                .build();

        return ActivityResponse.from(activityRepository.save(activity));
    }

    public List<ActivityResponse> getAll(Long userId, ActivityType type, LocalDateTime from, LocalDateTime to) {
        List<Activity> activities;

        if (type != null && from != null && to != null) {
            activities = activityRepository.findByUserIdAndTypeAndActivityDateBetweenOrderByActivityDateDesc(userId, type, from, to);
        } else if (type != null) {
            activities = activityRepository.findByUserIdAndTypeOrderByActivityDateDesc(userId, type);
        } else if (from != null && to != null) {
            activities = activityRepository.findByUserIdAndActivityDateBetweenOrderByActivityDateDesc(userId, from, to);
        } else {
            activities = activityRepository.findByUserIdOrderByActivityDateDesc(userId);
        }

        return activities.stream().map(ActivityResponse::from).collect(Collectors.toList());
    }

    public ActivityResponse getById(Long userId, Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found: " + activityId));
        if (!activity.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        return ActivityResponse.from(activity);
    }

    public ActivityResponse update(Long userId, Long activityId, ActivityRequest request) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found: " + activityId));
        if (!activity.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        if (request.getType() != null)             activity.setType(request.getType());
        if (request.getDurationMinutes() != null)  activity.setDurationMinutes(request.getDurationMinutes());
        if (request.getDistanceKm() != null)       activity.setDistanceKm(request.getDistanceKm());
        if (request.getCaloriesBurned() != null)   activity.setCaloriesBurned(request.getCaloriesBurned());
        if (request.getAverageSpeedKmh() != null)  activity.setAverageSpeedKmh(request.getAverageSpeedKmh());
        if (request.getAverageHeartRate() != null) activity.setAverageHeartRate(request.getAverageHeartRate());
        if (request.getAverageCadence() != null)   activity.setAverageCadence(request.getAverageCadence());
        if (request.getNotes() != null)            activity.setNotes(request.getNotes());
        if (request.getActivityDate() != null)     activity.setActivityDate(request.getActivityDate());

        return ActivityResponse.from(activityRepository.save(activity));
    }

    public void delete(Long userId, Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found: " + activityId));
        if (!activity.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        activityRepository.delete(activity);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    }
}
