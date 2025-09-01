package com.epam.gym.reporting.dto.report;

import lombok.Data;
import java.util.List;

@Data
public class SalesStatisticsReportDTO {
    private String periodStart;
    private String periodEnd;
    private String generatedAt;
    private List<LocationStatistics> locations;

    @Data
    public static class LocationStatistics {
        private String location;
        private List<WorkoutTypeStatistics> workoutTypes;
    }

    @Data
    public static class WorkoutTypeStatistics {
        private String workoutType;
        private int workoutsLead;
        private double attendanceRatePercent;
        private double attendanceDeltaPercent;
        private double averageFeedback;
        private int minimumFeedback;
        private double minFeedbackDeltaPercent;
    }
}