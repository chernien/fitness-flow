package com.fitness.fitness_app.service;

import com.fitness.fitness_app.dto.request.InjuryRequest;
import com.fitness.fitness_app.dto.request.RecoveryLogRequest;
import com.fitness.fitness_app.entity.Injury;
import com.fitness.fitness_app.entity.RecoveryLog;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.repository.InjuryRepository;
import com.fitness.fitness_app.repository.RecoveryLogRepository;
import com.fitness.fitness_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecoveryService {

    private final RecoveryLogRepository recoveryLogRepository;
    private final InjuryRepository injuryRepository;
    private final UserRepository userRepository;

    public RecoveryLog createLog(Long userId, RecoveryLogRequest request) {
        User user = findUser(userId);

        RecoveryLog log = RecoveryLog.builder()
                .user(user)
                .logDate(request.getLogDate() != null ? request.getLogDate() : LocalDate.now())
                .sleepHours(request.getSleepHours())
                .restingHeartRate(request.getRestingHeartRate())
                .stressLevel(request.getStressLevel())
                .fatigueLevel(request.getFatigueLevel())
                .hydrationLiters(request.getHydrationLiters())
                .stretchingDone(request.getStretchingDone())
                .notes(request.getNotes())
                .restAdvice(generateRestAdvice(request))
                .build();

        return recoveryLogRepository.save(log);
    }

    public List<RecoveryLog> getLogs(Long userId) {
        return recoveryLogRepository.findByUserIdOrderByLogDateDesc(userId);
    }

    public RecoveryLog updateLog(Long userId, Long logId, RecoveryLogRequest request) {
        RecoveryLog log = recoveryLogRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Recovery log not found"));
        if (!log.getUser().getId().equals(userId)) throw new RuntimeException("Access denied");

        if (request.getSleepHours() != null)       log.setSleepHours(request.getSleepHours());
        if (request.getRestingHeartRate() != null) log.setRestingHeartRate(request.getRestingHeartRate());
        if (request.getStressLevel() != null)      log.setStressLevel(request.getStressLevel());
        if (request.getFatigueLevel() != null)     log.setFatigueLevel(request.getFatigueLevel());
        if (request.getHydrationLiters() != null)  log.setHydrationLiters(request.getHydrationLiters());
        if (request.getStretchingDone() != null)   log.setStretchingDone(request.getStretchingDone());
        if (request.getNotes() != null)            log.setNotes(request.getNotes());

        return recoveryLogRepository.save(log);
    }

    public Injury createInjury(Long userId, InjuryRequest request) {
        User user = findUser(userId);

        Injury injury = Injury.builder()
                .user(user)
                .bodyPart(request.getBodyPart())
                .description(request.getDescription())
                .severity(request.getSeverity())
                .injuryDate(request.getInjuryDate())
                .treatment(request.getTreatment())
                .resolved(false)
                .build();

        return injuryRepository.save(injury);
    }

    public List<Injury> getInjuries(Long userId) {
        return injuryRepository.findByUserIdOrderByInjuryDateDesc(userId);
    }

    public Injury resolveInjury(Long userId, Long injuryId) {
        Injury injury = injuryRepository.findById(injuryId)
                .orElseThrow(() -> new RuntimeException("Injury not found"));
        if (!injury.getUser().getId().equals(userId)) throw new RuntimeException("Access denied");

        injury.setResolved(true);
        injury.setResolvedDate(LocalDate.now());
        return injuryRepository.save(injury);
    }

    private String generateRestAdvice(RecoveryLogRequest request) {
        if (request.getFatigueLevel() != null && request.getFatigueLevel() >= 8) {
            return "Haute fatigue détectée. Repos complet recommandé. Évitez les entraînements intenses.";
        }
        if (request.getSleepHours() != null && request.getSleepHours() < 6) {
            return "Sommeil insuffisant. Privilégiez une bonne nuit de sommeil avant le prochain entraînement.";
        }
        if (request.getStressLevel() != null && request.getStressLevel() >= 7) {
            return "Niveau de stress élevé. Considérez du yoga ou de la méditation pour la récupération.";
        }
        return "Récupération normale. Continuez avec votre programme habituel.";
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }
}
