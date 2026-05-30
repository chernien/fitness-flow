package com.fitness.fitness_app.controller;

import com.fitness.fitness_app.dto.response.ApiResponse;
import com.fitness.fitness_app.entity.Report;
import com.fitness.fitness_app.entity.User;
import com.fitness.fitness_app.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * POST /api/reports/weekly
     * Générer un rapport hebdomadaire
     */
    @PostMapping("/weekly")
    public ResponseEntity<ApiResponse<Report>> generateWeekly(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Rapport hebdomadaire généré",
                reportService.generateWeeklyReport(user.getId())));
    }

    /**
     * POST /api/reports/monthly
     * Générer un rapport mensuel
     */
    @PostMapping("/monthly")
    public ResponseEntity<ApiResponse<Report>> generateMonthly(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Rapport mensuel généré",
                reportService.generateMonthlyReport(user.getId())));
    }

    /**
     * GET /api/reports
     * Historique des rapports générés
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Report>>> getAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getUserReports(user.getId())));
    }

    /**
     * GET /api/reports/export?format=csv
     * Exporter les rapports en CSV (partage avec coach/médecin)
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "csv") String format) {

        String csvContent = reportService.exportToCsv(user.getId());
        byte[] data = csvContent.getBytes();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "fitness-report.csv");
        headers.setContentLength(data.length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }
}
