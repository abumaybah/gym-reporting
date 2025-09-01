package com.epam.gym.reporting.service;

import com.epam.gym.reporting.dto.report.CoachPerformanceReportDTO;
import com.epam.gym.reporting.dto.report.SalesStatisticsReportDTO;

public interface ExcelExportService {
    byte[] exportCombinedReportsToExcel(CoachPerformanceReportDTO coachReport,
                                        SalesStatisticsReportDTO salesReport);
    byte[] exportCombinedReportsToCsv(CoachPerformanceReportDTO coachReport,
                                      SalesStatisticsReportDTO salesReport);
}
