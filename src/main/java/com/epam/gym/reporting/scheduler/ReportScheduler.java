package com.epam.gym.reporting.scheduler;

import com.epam.gym.reporting.service.ReportGenerationService;
import com.epam.gym.reporting.service.ReportEmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReportScheduler {

    private final ReportGenerationService reportGenerationService;
    private final ReportEmailService reportEmailService;

    // Run every Monday at 9 AM
    @Scheduled(cron = "0 0 9 * * MON")
    public void generateWeeklyReports() {
        log.info("Starting scheduled weekly report generation");

        try {
            // Generate reports
            Map<String, Object> reportResult = reportGenerationService.generateAndStoreReports();
            log.info("Reports generated successfully: {}", reportResult);

            // Send emails
            int emailsSent = reportEmailService.sendReportsToAdmins(
                    (String) reportResult.get("excelFile"),
                    (String) reportResult.get("csvFile")
            );
            log.info("Sent {} emails to admins", emailsSent);

        } catch (Exception e) {
            log.error("Error in scheduled report generation", e);
        }
    }
}