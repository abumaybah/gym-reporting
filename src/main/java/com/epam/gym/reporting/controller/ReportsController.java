package com.epam.gym.reporting.controller;

import com.epam.gym.reporting.service.ReportGenerationService;
import com.epam.gym.reporting.service.ReportEmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportsController {

    private final ReportGenerationService reportGenerationService;
    private final ReportEmailService reportEmailService;

    @PostMapping("/send-report")
    public ResponseEntity<Map<String, Object>> sendReport(@RequestParam(required = false) boolean skipEmail) {
        log.info("Manual report generation triggered");
        Map<String, Object> response = new HashMap<>();

        try {
            // Generate reports
            Map<String, Object> reportResult = reportGenerationService.generateAndStoreReports();
            response.putAll(reportResult);

            // Send emails unless skipped
            if (!skipEmail) {
                int emailsSent = reportEmailService.sendReportsToAdmins(
                        (String) reportResult.get("excelFile"),
                        (String) reportResult.get("csvFile")
                );
                response.put("emailsSent", emailsSent);
            }

            response.put("status", "SUCCESS");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error generating report", e);
            response.put("status", "ERROR");
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Reporting service is healthy");
    }
}