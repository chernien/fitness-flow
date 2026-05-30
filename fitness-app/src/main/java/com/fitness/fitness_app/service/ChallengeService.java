package com.fitness.fitness_app.service;

import com.fitness.fitness_app.dto.request.ChallengeRequest;
import com.fitness.fitness_app.entity.Badge;
import com.fitness.fitness_app.entity.Challenge;
import com.fitness.fitness_app.entity.ChallengeParticipant;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.UserBadge;
import com.fitness.fitness_app.entity.enums.ChallengeStatus;
import com.fitness.fitness_app.repository.BadgeRepository;
import com.fitness.fitness_app.repository.ChallengeParticipantRepository;
import com.fitness.fitness_app.repository.ChallengeRepository;
import com.fitness.fitness_app.repository.UserBadgeRepository;
import com.fitness.fitness_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final ChallengeParticipantRepository participantRepository;
    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserRepository userRepository;

    public Challenge createChallenge(Long userId, ChallengeRequest request) {
        User user = findUser(userId);

        Challenge challenge = Challenge.builder()
                .creator(user)
                .name(request.getName())
                .description(request.getDescription())
                .activityType(request.getActivityType())
                .targetValue(request.getTargetValue())
                .unit(request.getUnit())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(ChallengeStatus.UPCOMING)
                .build();

        return challengeRepository.save(challenge);
    }

    public List<Challenge> getAllChallenges() {
        return challengeRepository.findAll();
    }

    public List<Challenge> getActiveChallenges() {
        return challengeRepository.findByStatusOrderByStartDateAsc(ChallengeStatus.ACTIVE);
    }

    public ChallengeParticipant joinChallenge(Long userId, Long challengeId) {
        User user = findUser(userId);
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        if (participantRepository.existsByChallengeIdAndUserId(challengeId, userId)) {
            throw new RuntimeException("Already participating in this challenge");
        }

        ChallengeParticipant participant = ChallengeParticipant.builder()
                .challenge(challenge)
                .user(user)
                .score(0.0)
                .build();

        return participantRepository.save(participant);
    }

    public List<ChallengeParticipant> getLeaderboard(Long challengeId) {
        return participantRepository.findByChallengeIdOrderByScoreDesc(challengeId);
    }

    public ChallengeParticipant updateScore(Long userId, Long challengeId, Double score) {
        ChallengeParticipant participant = participantRepository
                .findByChallengeIdAndUserId(challengeId, userId)
                .orElseThrow(() -> new RuntimeException("Not participating in this challenge"));

        participant.setScore(score);
        return participantRepository.save(participant);
    }

    public List<Badge> getAllBadges() {
        return badgeRepository.findAll();
    }

    public List<UserBadge> getUserBadges(Long userId) {
        return userBadgeRepository.findByUserIdOrderByEarnedAtDesc(userId);
    }

    public UserBadge awardBadge(Long userId, Long badgeId) {
        if (userBadgeRepository.existsByUserIdAndBadgeId(userId, badgeId)) {
            throw new RuntimeException("Badge already earned");
        }

        User user = findUser(userId);
        Badge badge = badgeRepository.findById(badgeId)
                .orElseThrow(() -> new RuntimeException("Badge not found"));

        return userBadgeRepository.save(UserBadge.builder().user(user).badge(badge).build());
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }
}
