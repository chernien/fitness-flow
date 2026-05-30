package com.fitness.fitness_app.service;

import com.fitness.fitness_app.dto.request.GoalRequest;
import com.fitness.fitness_app.dto.response.GoalResponse;
import com.fitness.fitness_app.entity.Goal;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.enums.GoalStatus;
import com.fitness.fitness_app.repository.GoalRepository;
import com.fitness.fitness_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    public GoalResponse create(Long userId, GoalRequest request) {
        User user = findUser(userId);

        Goal goal = Goal.builder()
                .user(user)
                .type(request.getType())
                .title(request.getTitle())
                .description(request.getDescription())
                .targetValue(request.getTargetValue())
                .currentValue(0.0)
                .unit(request.getUnit())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(GoalStatus.IN_PROGRESS)
                .build();

        return GoalResponse.from(goalRepository.save(goal));
    }

    public List<GoalResponse> getAll(Long userId) {
        return goalRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(GoalResponse::from).collect(Collectors.toList());
    }

    public GoalResponse getById(Long userId, Long goalId) {
        Goal goal = findGoal(userId, goalId);
        return GoalResponse.from(goal);
    }

    public GoalResponse update(Long userId, Long goalId, GoalRequest request) {
        Goal goal = findGoal(userId, goalId);

        if (request.getTitle() != null)       goal.setTitle(request.getTitle());
        if (request.getDescription() != null) goal.setDescription(request.getDescription());
        if (request.getTargetValue() != null) goal.setTargetValue(request.getTargetValue());
        if (request.getUnit() != null)        goal.setUnit(request.getUnit());
        if (request.getStartDate() != null)   goal.setStartDate(request.getStartDate());
        if (request.getEndDate() != null)     goal.setEndDate(request.getEndDate());

        return GoalResponse.from(goalRepository.save(goal));
    }

    public GoalResponse updateProgress(Long userId, Long goalId, Double newValue) {
        Goal goal = findGoal(userId, goalId);
        goal.setCurrentValue(newValue);

        if (goal.getTargetValue() != null && newValue >= goal.getTargetValue()) {
            goal.setStatus(GoalStatus.COMPLETED);
        }

        return GoalResponse.from(goalRepository.save(goal));
    }

    public void delete(Long userId, Long goalId) {
        Goal goal = findGoal(userId, goalId);
        goalRepository.delete(goal);
    }

    private Goal findGoal(Long userId, Long goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Goal not found: " + goalId));
        if (!goal.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        return goal;
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }
}
