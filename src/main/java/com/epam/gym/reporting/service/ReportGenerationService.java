package com.epam.gym.reporting.service;

import com.epam.gym.reporting.dto.report.CoachPerformanceReportDTO;
import com.epam.gym.reporting.dto.report.SalesStatisticsReportDTO;
import java.util.Map;

public interface ReportGenerationService {
    Map<String, Object> generateAndStoreReports();
    CoachPerformanceReportDTO generateCoachPerformanceReport(String startDate, String endDate);
    SalesStatisticsReportDTO generateSalesStatisticsReport(String startDate, String endDate);
}
