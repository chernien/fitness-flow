package com.fitness.fitness_app.service;

import com.fitness.fitness_app.entity.TrainingProgram;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.UserProgram;
import com.fitness.fitness_app.entity.enums.DifficultyLevel;
import com.fitness.fitness_app.entity.enums.ProgramType;
import com.fitness.fitness_app.repository.ProgramSessionRepository;
import com.fitness.fitness_app.repository.TrainingProgramRepository;
import com.fitness.fitness_app.repository.UserProgramRepository;
import com.fitness.fitness_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgramService {

    private final TrainingProgramRepository programRepository;
    private final UserProgramRepository userProgramRepository;
    private final ProgramSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public List<TrainingProgram> getAllPrograms(ProgramType type, DifficultyLevel level) {
        if (type != null && level != null) return programRepository.findByTypeAndDifficultyLevel(type, level);
        if (type != null) return programRepository.findByType(type);
        if (level != null) return programRepository.findByDifficultyLevel(level);
        return programRepository.findAll();
    }

    public TrainingProgram getProgramById(Long programId) {
        return programRepository.findById(programId)
                .orElseThrow(() -> new RuntimeException("Program not found: " + programId));
    }

    public UserProgram enrollUser(Long userId, Long programId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        TrainingProgram program = getProgramById(programId);

        if (userProgramRepository.findByUserIdAndProgramId(userId, programId).isPresent()) {
            throw new RuntimeException("Already enrolled in this program");
        }

        UserProgram userProgram = UserProgram.builder()
                .user(user)
                .program(program)
                .startDate(LocalDate.now())
                .endDate(program.getDurationWeeks() != null
                        ? LocalDate.now().plusWeeks(program.getDurationWeeks()) : null)
                .active(true)
                .currentWeek(1)
                .currentDay(1)
                .build();

        return userProgramRepository.save(userProgram);
    }

    public List<UserProgram> getUserPrograms(Long userId) {
        return userProgramRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public UserProgram updateProgress(Long userId, Long userProgramId, Integer week, Integer day, String customizations) {
        UserProgram up = userProgramRepository.findById(userProgramId)
                .orElseThrow(() -> new RuntimeException("User program not found"));
        if (!up.getUser().getId().equals(userId)) throw new RuntimeException("Access denied");

        if (week != null)            up.setCurrentWeek(week);
        if (day != null)             up.setCurrentDay(day);
        if (customizations != null)  up.setCustomizations(customizations);

        return userProgramRepository.save(up);
    }
}
