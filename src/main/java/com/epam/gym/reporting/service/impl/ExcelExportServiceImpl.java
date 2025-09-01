package com.epam.gym.reporting.service.impl;

import com.epam.gym.reporting.dto.report.CoachPerformanceReportDTO;
import com.epam.gym.reporting.dto.report.SalesStatisticsReportDTO;
import com.epam.gym.reporting.service.ExcelExportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.time.LocalDateTime;

@Service
@Slf4j
public class ExcelExportServiceImpl implements ExcelExportService {

    @Override
    public byte[] exportCombinedReportsToExcel(CoachPerformanceReportDTO coachReport,
                                               SalesStatisticsReportDTO salesReport) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Sheet 1: Coach Performance
            Sheet coachSheet = workbook.createSheet("Coach Performance");
            writeCoachPerformanceSheet(coachSheet, coachReport);

            // Sheet 2: Sales Statistics
            Sheet salesSheet = workbook.createSheet("Sales Statistics");
            writeSalesStatisticsSheet(salesSheet, salesReport);

            // Sheet 3: Report Info
            Sheet infoSheet = workbook.createSheet("Report Info");
            writeReportInfoSheet(infoSheet, coachReport, salesReport);

            workbook.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Error creating Excel report", e);
            throw new RuntimeException("Failed to create Excel report", e);
        }
    }

    @Override
    public byte[] exportCombinedReportsToCsv(CoachPerformanceReportDTO coachReport,
                                             SalesStatisticsReportDTO salesReport) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(out)) {

            // Write Coach Performance section
            writer.println("=== COACH PERFORMANCE REPORT ===");
            writer.println("Report Period: " + coachReport.getPeriodStart() + " to " + coachReport.getPeriodEnd());
            writer.println("Generated: " + LocalDateTime.now());
            writer.println();
            writeCoachPerformanceCsv(writer, coachReport);

            writer.println();
            writer.println("=== SALES STATISTICS REPORT ===");
            writer.println("Report Period: " + salesReport.getPeriodStart() + " to " + salesReport.getPeriodEnd());
            writer.println();
            writeSalesStatisticsCsv(writer, salesReport);

            writer.flush();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Error creating CSV report", e);
            throw new RuntimeException("Failed to create CSV report", e);
        }
    }

    private void writeCoachPerformanceSheet(Sheet sheet, CoachPerformanceReportDTO report) {
        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Gym Location", "Coach Name", "Coach Email", "Period Start", "Period End",
                "Workouts Lead", "Delta %", "Avg Feedback", "Min Feedback", "Delta Min %"};

        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Add data rows
        int rowNum = 1;
        for (CoachPerformanceReportDTO.CoachPerformanceData coach : report.getCoaches()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(coach.getLocation());
            row.createCell(1).setCellValue(coach.getCoachName());
            row.createCell(2).setCellValue(coach.getCoachEmail());
            row.createCell(3).setCellValue(report.getPeriodStart());
            row.createCell(4).setCellValue(report.getPeriodEnd());
            row.createCell(5).setCellValue(coach.getWorkoutsLead());
            row.createCell(6).setCellValue(String.format("%+.1f%%", coach.getWorkoutsDeltaPercent()));
            row.createCell(7).setCellValue(coach.getAverageFeedback());
            row.createCell(8).setCellValue(coach.getMinimumFeedback());
            row.createCell(9).setCellValue(String.format("%+.1f%%", coach.getMinFeedbackDeltaPercent()));
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void writeSalesStatisticsSheet(Sheet sheet, SalesStatisticsReportDTO report) {
        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Gym Location", "Workout Type", "Period Start", "Period End",
                "Workouts Lead", "Attendance %", "Delta %", "Avg Feedback", "Min Feedback", "Delta Min %"};

        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Add data rows
        int rowNum = 1;
        for (SalesStatisticsReportDTO.LocationStatistics location : report.getLocations()) {
            for (SalesStatisticsReportDTO.WorkoutTypeStatistics workout : location.getWorkoutTypes()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(location.getLocation());
                row.createCell(1).setCellValue(workout.getWorkoutType());
                row.createCell(2).setCellValue(report.getPeriodStart());
                row.createCell(3).setCellValue(report.getPeriodEnd());
                row.createCell(4).setCellValue(workout.getWorkoutsLead());
                row.createCell(5).setCellValue(String.format("%.1f%%", workout.getAttendanceRatePercent()));
                row.createCell(6).setCellValue(String.format("%+.1f%%", workout.getAttendanceDeltaPercent()));
                row.createCell(7).setCellValue(workout.getAverageFeedback());
                row.createCell(8).setCellValue(workout.getMinimumFeedback());
                row.createCell(9).setCellValue(String.format("%+.1f%%", workout.getMinFeedbackDeltaPercent()));
            }
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void writeReportInfoSheet(Sheet sheet, CoachPerformanceReportDTO coachReport,
                                      SalesStatisticsReportDTO salesReport) {
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        int rowNum = 0;

        Row row0 = sheet.createRow(rowNum++);
        Cell cell0 = row0.createCell(0);
        cell0.setCellValue("Report Generated");
        cell0.setCellStyle(headerStyle);
        row0.createCell(1).setCellValue(LocalDateTime.now().toString());

        Row row1 = sheet.createRow(rowNum++);
        Cell cell1 = row1.createCell(0);
        cell1.setCellValue("Report Period");
        cell1.setCellStyle(headerStyle);
        row1.createCell(1).setCellValue(coachReport.getPeriodStart() + " to " + coachReport.getPeriodEnd());

        Row row2 = sheet.createRow(rowNum++);
        Cell cell2 = row2.createCell(0);
        cell2.setCellValue("Total Coaches");
        cell2.setCellStyle(headerStyle);
        row2.createCell(1).setCellValue(coachReport.getCoaches().size());

        Row row3 = sheet.createRow(rowNum++);
        Cell cell3 = row3.createCell(0);
        cell3.setCellValue("Total Locations");
        cell3.setCellStyle(headerStyle);
        row3.createCell(1).setCellValue(salesReport.getLocations().size());

        Row row4 = sheet.createRow(rowNum++);
        Cell cell4 = row4.createCell(0);
        cell4.setCellValue("Total Workouts");
        cell4.setCellStyle(headerStyle);
        row4.createCell(1).setCellValue(coachReport.getSummary().getTotalWorkouts());

        Row row5 = sheet.createRow(rowNum++);
        Cell cell5 = row5.createCell(0);
        cell5.setCellValue("Average Rating");
        cell5.setCellStyle(headerStyle);
        row5.createCell(1).setCellValue(String.format("%.2f", coachReport.getSummary().getAverageRating()));

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private void writeCoachPerformanceCsv(PrintWriter writer, CoachPerformanceReportDTO report) {
        writer.println("Gym Location,Coach Name,Coach Email,Period Start,Period End," +
                "Workouts Lead,Delta %,Avg Feedback,Min Feedback,Delta Min %");

        for (CoachPerformanceReportDTO.CoachPerformanceData coach : report.getCoaches()) {
            writer.printf("%s,%s,%s,%s,%s,%d,%+.1f%%,%.1f,%d,%+.1f%%%n",
                    coach.getLocation(),
                    coach.getCoachName(),
                    coach.getCoachEmail(),
                    report.getPeriodStart(),
                    report.getPeriodEnd(),
                    coach.getWorkoutsLead(),
                    coach.getWorkoutsDeltaPercent(),
                    coach.getAverageFeedback(),
                    coach.getMinimumFeedback(),
                    coach.getMinFeedbackDeltaPercent()
            );
        }
    }

    private void writeSalesStatisticsCsv(PrintWriter writer, SalesStatisticsReportDTO report) {
        writer.println("Gym Location,Workout Type,Period Start,Period End," +
                "Workouts Lead,Attendance %,Delta %,Avg Feedback,Min Feedback,Delta Min %");

        for (SalesStatisticsReportDTO.LocationStatistics location : report.getLocations()) {
            for (SalesStatisticsReportDTO.WorkoutTypeStatistics workout : location.getWorkoutTypes()) {
                writer.printf("%s,%s,%s,%s,%d,%.1f%%,%+.1f%%,%.1f,%d,%+.1f%%%n",
                        location.getLocation(),
                        workout.getWorkoutType(),
                        report.getPeriodStart(),
                        report.getPeriodEnd(),
                        workout.getWorkoutsLead(),
                        workout.getAttendanceRatePercent(),
                        workout.getAttendanceDeltaPercent(),
                        workout.getAverageFeedback(),
                        workout.getMinimumFeedback(),
                        workout.getMinFeedbackDeltaPercent()
                );
            }
        }
    }
}