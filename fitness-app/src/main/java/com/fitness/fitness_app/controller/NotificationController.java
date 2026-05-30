package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.entity.Notification;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.entity.enums.NotificationType;
import com.fitness.fitness_app.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * GET /api/notifications
     * Toutes les notifications de l'utilisateur
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Notification>>> getAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getNotifications(user.getId())));
    }

    /**
     * GET /api/notifications/unread
     * Notifications non lues
     */
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<Notification>>> getUnread(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getUnreadNotifications(user.getId())));
    }

    /**
     * GET /api/notifications/count
     * Nombre de notifications non lues
     */
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> countUnread(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.countUnread(user.getId())));
    }

    /**
     * PATCH /api/notifications/{id}/read
     * Marquer une notification comme lue
     */
    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Notification>> markAsRead(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Notification lue",
                notificationService.markAsRead(user.getId(), id)));
    }

    /**
     * PATCH /api/notifications/read-all
     * Marquer toutes les notifications comme lues
     */
    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(@AuthenticationPrincipal User user) {
        notificationService.markAllAsRead(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Toutes les notifications lues", null));
    }

    /**
     * POST /api/notifications/schedule
     * Programmer une notification push (entraînement, hydratation, récupération...)
     */
    @PostMapping("/schedule")
    public ResponseEntity<ApiResponse<Notification>> schedule(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> body) {
        NotificationType type = NotificationType.valueOf(body.getOrDefault("type", "GENERAL"));
        String title = body.getOrDefault("title", "Rappel");
        String message = body.get("message");
        LocalDateTime scheduledAt = body.containsKey("scheduledAt")
                ? LocalDateTime.parse(body.get("scheduledAt")) : LocalDateTime.now();

        Notification n = notificationService.scheduleNotification(user.getId(), type, title, message, scheduledAt);
        return ResponseEntity.ok(ApiResponse.success("Notification programmée", n));
    }

    /**
     * DELETE /api/notifications/{id}
     * Supprimer une notification
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        notificationService.deleteNotification(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Notification supprimée", null));
    }
}
