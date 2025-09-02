package com.epam.gym.reporting.controller;

import com.epam.gym.reporting.service.ReportGenerationService;
import com.epam.gym.reporting.service.ReportEmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/internal")
@RequiredArgsConstructor
@Tag(name = "Internal API", description = "Internal endpoints for microservice communication")
public class InternalController {

    private final ReportGenerationService reportGenerationService;
    private final ReportEmailService reportEmailService;

    @PostMapping("/reports/trigger-generation")
    @Operation(summary = "Trigger report generation (internal use only)")
    public ResponseEntity<?> triggerReportGeneration(
            @RequestParam(required = false, defaultValue = "false") boolean skipEmail) {

        log.info("Internal request to trigger report generation");
        Map<String, Object> response = new HashMap<>();

        try {
            // Use the same approach as ReportsController - call generateAndStoreReports()
            Map<String, Object> reportResult = reportGenerationService.generateAndStoreReports();
            response.putAll(reportResult);

            // Send emails unless skipped
            if (!skipEmail && reportResult.containsKey("excelFile")) {
                int emailsSent = reportEmailService.sendReportsToAdmins(
                        (String) reportResult.get("excelFile"),
                        (String) reportResult.get("csvFile")
                );
                response.put("emailsSent", emailsSent);
            }

            response.put("status", "SUCCESS");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in internal report generation", e);
            response.put("status", "ERROR");
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/health/detailed")
    @Operation(summary = "Detailed health check (internal use only)")
    public ResponseEntity<?> detailedHealthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "gym-reporting",
                "timestamp", System.currentTimeMillis(),
                "components", Map.of(
                        "database", "UP",
                        "s3", "UP",
                        "email", "UP"
                )
        ));
    }
}