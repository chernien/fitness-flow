package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.request.ChallengeRequest;
import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.entity.Badge;
import com.fitness.fitness_app.entity.Challenge;
import com.fitness.fitness_app.entity.ChallengeParticipant;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.UserBadge;
import com.fitness.fitness_app.service.ChallengeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
public class CommunityController {

    private final ChallengeService challengeService;

    /**
     * POST /api/community/challenges
     * Créer un défi entre amis
     */
    @PostMapping("/challenges")
    public ResponseEntity<ApiResponse<Challenge>> createChallenge(
            @AuthenticationPrincipal User user,
            @RequestBody ChallengeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Défi créé", challengeService.createChallenge(user.getId(), request)));
    }

    /**
     * GET /api/community/challenges
     * Tous les défis
     */
    @GetMapping("/challenges")
    public ResponseEntity<ApiResponse<List<Challenge>>> getAllChallenges() {
        return ResponseEntity.ok(ApiResponse.success(challengeService.getAllChallenges()));
    }

    /**
     * GET /api/community/challenges/active
     * Défis actifs
     */
    @GetMapping("/challenges/active")
    public ResponseEntity<ApiResponse<List<Challenge>>> getActiveChallenges() {
        return ResponseEntity.ok(ApiResponse.success(challengeService.getActiveChallenges()));
    }

    /**
     * POST /api/community/challenges/{id}/join
     * Rejoindre un défi
     */
    @PostMapping("/challenges/{id}/join")
    public ResponseEntity<ApiResponse<ChallengeParticipant>> joinChallenge(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Défi rejoint",
                challengeService.joinChallenge(user.getId(), id)));
    }

    /**
     * GET /api/community/challenges/{id}/leaderboard
     * Classement d'un défi
     */
    @GetMapping("/challenges/{id}/leaderboard")
    public ResponseEntity<ApiResponse<List<ChallengeParticipant>>> getLeaderboard(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(challengeService.getLeaderboard(id)));
    }

    /**
     * PATCH /api/community/challenges/{id}/score
     * Mettre à jour son score dans un défi
     */
    @PatchMapping("/challenges/{id}/score")
    public ResponseEntity<ApiResponse<ChallengeParticipant>> updateScore(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody Map<String, Double> body) {
        return ResponseEntity.ok(ApiResponse.success("Score mis à jour",
                challengeService.updateScore(user.getId(), id, body.get("score"))));
    }

    /**
     * GET /api/community/badges
     * Liste de tous les badges disponibles
     */
    @GetMapping("/badges")
    public ResponseEntity<ApiResponse<List<Badge>>> getAllBadges() {
        return ResponseEntity.ok(ApiResponse.success(challengeService.getAllBadges()));
    }

    /**
     * GET /api/community/badges/me
     * Mes badges
     */
    @GetMapping("/badges/me")
    public ResponseEntity<ApiResponse<List<UserBadge>>> getMyBadges(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(challengeService.getUserBadges(user.getId())));
    }
}
