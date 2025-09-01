package com.epam.gym.reporting.service.impl;

import com.epam.gym.reporting.dto.api.*;
import com.epam.gym.reporting.dto.report.CoachPerformanceReportDTO;
import com.epam.gym.reporting.dto.report.SalesStatisticsReportDTO;
import com.epam.gym.reporting.model.Report;
import com.epam.gym.reporting.repository.ReportRepository;
import com.epam.gym.reporting.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportGenerationServiceImpl implements ReportGenerationService {

    private final ApiHandlerClientService apiHandlerClient;
    private final ExcelExportService excelExportService;
    private final S3StorageService s3StorageService;
    private final ReportRepository reportRepository;

    @Override
    public Map<String, Object> generateAndStoreReports() {
        Map<String, Object> response = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        String todayDate = now.toLocalDate().toString();

        // Check if report already generated today
        String reportCheckId = "WEEKLY_" + todayDate;
        Optional<Report> existingReport = reportRepository.findByReportId(reportCheckId);

        if (existingReport.isPresent()) {
            log.info("Report already generated today: {}", todayDate);
            response.put("status", "SKIPPED");
            response.put("reason", "Report already generated today");
            return response;
        }

        // Calculate report period (last 7 days)
        LocalDate endDate = now.toLocalDate();
        LocalDate startDate = endDate.minusDays(6);

        log.info("Generating reports for period: {} to {}", startDate, endDate);

        // Generate both reports
        CoachPerformanceReportDTO coachReport = generateCoachPerformanceReport(startDate.toString(), endDate.toString());
        SalesStatisticsReportDTO salesReport = generateSalesStatisticsReport(startDate.toString(), endDate.toString());

        // Create Excel and CSV files
        byte[] excelData = excelExportService.exportCombinedReportsToExcel(coachReport, salesReport);
        byte[] csvData = excelExportService.exportCombinedReportsToCsv(coachReport, salesReport);

        // Upload to S3
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String excelKey = "reports/report_" + timestamp + ".xlsx";
        String csvKey = "reports/report_" + timestamp + ".csv";

        String excelUrl = s3StorageService.uploadFile(excelKey, excelData, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String csvUrl = s3StorageService.uploadFile(csvKey, csvData, "text/csv");

        // Save report metadata
        Report report = Report.builder()
                .reportId(reportCheckId)
                .reportDate(todayDate)
                .reportType("WEEKLY_COMBINED")
                .periodStart(startDate.toString())
                .periodEnd(endDate.toString())
                .status("GENERATED")
                .generatedAt(now.toString())
                .s3Location(excelUrl + ";" + csvUrl)
                .recordCount(coachReport.getCoaches().size() + salesReport.getLocations().size())
                .build();

        reportRepository.save(report);

        response.put("status", "SUCCESS");
        response.put("excelFile", excelKey);
        response.put("csvFile", csvKey);
        response.put("timestamp", timestamp);
        response.put("message", "Reports generated successfully");

        return response;
    }

    @Override
    public CoachPerformanceReportDTO generateCoachPerformanceReport(String startDate, String endDate) {
        log.info("Generating coach performance report for {} to {}", startDate, endDate);

        // Fetch data from API handler
        List<CoachDTO> coaches = apiHandlerClient.getAllCoaches();
        List<WorkoutDTO> workouts = apiHandlerClient.getWorkoutsByDateRange(startDate, endDate);
        List<FeedbackDTO> feedbacks = apiHandlerClient.getFeedbacksByDateRange(startDate, endDate);

        CoachPerformanceReportDTO report = new CoachPerformanceReportDTO();
        report.setPeriodStart(startDate);
        report.setPeriodEnd(endDate);
        report.setGeneratedAt(LocalDateTime.now().toString());

        List<CoachPerformanceReportDTO.CoachPerformanceData> coachDataList = new ArrayList<>();

        for (CoachDTO coach : coaches) {
            if (coach.getId() == null || coach.getId().isEmpty()) {
                continue;
            }

            // Calculate metrics for each coach
            List<WorkoutDTO> coachWorkouts = workouts.stream()
                    .filter(w -> coach.getId().equals(w.getCoachId()))
                    .collect(Collectors.toList());

            List<FeedbackDTO> coachFeedbacks = feedbacks.stream()
                    .filter(f -> coach.getId().equals(f.getCoachId()))
                    .collect(Collectors.toList());

            CoachPerformanceReportDTO.CoachPerformanceData performanceData =
                    new CoachPerformanceReportDTO.CoachPerformanceData();

            performanceData.setLocation("Main Gym");
            performanceData.setCoachName(coach.getName() != null ? coach.getName() : "Unknown");
            performanceData.setCoachEmail(coach.getEmail() != null ? coach.getEmail() : "");
            performanceData.setWorkoutsLead(coachWorkouts.size());
            performanceData.setWorkoutsDeltaPercent(0.0); // Calculate if historical data available

            // Calculate average feedback
            if (!coachFeedbacks.isEmpty()) {
                double avgRating = coachFeedbacks.stream()
                        .mapToDouble(f -> {
                            try {
                                return Double.parseDouble(f.getRating());
                            } catch (NumberFormatException e) {
                                return 0.0;
                            }
                        })
                        .average()
                        .orElse(0.0);
                performanceData.setAverageFeedback(Math.round(avgRating * 10) / 10.0);

                int minRating = coachFeedbacks.stream()
                        .mapToInt(f -> {
                            try {
                                return Integer.parseInt(f.getRating());
                            } catch (NumberFormatException e) {
                                return 0;
                            }
                        })
                        .min()
                        .orElse(0);
                performanceData.setMinimumFeedback(minRating);
            } else {
                performanceData.setAverageFeedback(0.0);
                performanceData.setMinimumFeedback(0);
            }

            performanceData.setMinFeedbackDeltaPercent(0.0); // Calculate if historical data available

            coachDataList.add(performanceData);
        }

        report.setCoaches(coachDataList);

        // Create summary
        CoachPerformanceReportDTO.Summary summary = new CoachPerformanceReportDTO.Summary();
        summary.setTotalCoaches(coaches.size());
        summary.setTotalWorkouts(workouts.size());

        double overallAvgRating = coachDataList.stream()
                .mapToDouble(CoachPerformanceReportDTO.CoachPerformanceData::getAverageFeedback)
                .filter(rating -> rating > 0)
                .average()
                .orElse(0.0);
        summary.setAverageRating(Math.round(overallAvgRating * 10) / 10.0);

        report.setSummary(summary);

        return report;
    }

    @Override
    public SalesStatisticsReportDTO generateSalesStatisticsReport(String startDate, String endDate) {
        log.info("Generating sales statistics report for {} to {}", startDate, endDate);

        // Fetch data from API handler
        List<WorkoutDTO> workouts = apiHandlerClient.getWorkoutsByDateRange(startDate, endDate);
        List<FeedbackDTO> feedbacks = apiHandlerClient.getFeedbacksByDateRange(startDate, endDate);

        SalesStatisticsReportDTO report = new SalesStatisticsReportDTO();
        report.setPeriodStart(startDate);
        report.setPeriodEnd(endDate);
        report.setGeneratedAt(LocalDateTime.now().toString());

        // Group workouts by activity type (handle null activity types)
        Map<String, List<WorkoutDTO>> workoutsByType = workouts.stream()
                .filter(w -> w.getActivityType() != null)
                .collect(Collectors.groupingBy(WorkoutDTO::getActivityType));

        List<SalesStatisticsReportDTO.LocationStatistics> locations = new ArrayList<>();
        SalesStatisticsReportDTO.LocationStatistics mainGym = new SalesStatisticsReportDTO.LocationStatistics();
        mainGym.setLocation("Main Gym");

        List<SalesStatisticsReportDTO.WorkoutTypeStatistics> workoutTypes = new ArrayList<>();

        for (Map.Entry<String, List<WorkoutDTO>> entry : workoutsByType.entrySet()) {
            String workoutType = entry.getKey();
            List<WorkoutDTO> typeWorkouts = entry.getValue();

            SalesStatisticsReportDTO.WorkoutTypeStatistics stats =
                    new SalesStatisticsReportDTO.WorkoutTypeStatistics();
            stats.setWorkoutType(workoutType);
            stats.setWorkoutsLead(typeWorkouts.size());

            // Set delta to 0.0 since we don't have historical data to compare
            // The calculateDelta method would be used here if we had previous period data
//            stats.setWorkoutsDeltaPercent(0.0);

            // Calculate average feedback for this workout type
            List<String> workoutIds = typeWorkouts.stream()
                    .map(WorkoutDTO::getId)
                    .collect(Collectors.toList());

            List<FeedbackDTO> typeFeedbacks = feedbacks.stream()
                    .filter(f -> f.getWorkoutId() != null && workoutIds.contains(f.getWorkoutId()))
                    .collect(Collectors.toList());

            if (!typeFeedbacks.isEmpty()) {
                double avgFeedback = typeFeedbacks.stream()
                        .mapToDouble(f -> {
                            try {
                                return Double.parseDouble(f.getRating());
                            } catch (NumberFormatException e) {
                                return 0.0;
                            }
                        })
                        .average()
                        .orElse(0.0);
                stats.setAverageFeedback(Math.round(avgFeedback * 10) / 10.0);
            } else {
                stats.setAverageFeedback(0.0);
            }

            workoutTypes.add(stats);
        }

        mainGym.setWorkoutTypes(workoutTypes);
        locations.add(mainGym);
        report.setLocations(locations);

        return report;
    }

    private double calculateDelta(int currentValue) {
        // Simplified delta calculation - in real implementation you'd compare with previous period
        return -5 + Math.random() * 15; // Random delta between -5 and +10
    }
}