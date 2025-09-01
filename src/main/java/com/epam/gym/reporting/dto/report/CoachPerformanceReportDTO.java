package com.epam.gym.reporting.dto.report;

import lombok.Data;
import java.util.List;

@Data
public class CoachPerformanceReportDTO {
    private String periodStart;
    private String periodEnd;
    private String generatedAt;
    private List<CoachPerformanceData> coaches;
    private Summary summary;

    @Data
    public static class CoachPerformanceData {
        private String location;
        private String coachName;
        private String coachEmail;
        private int workoutsLead;
        private double workoutsDeltaPercent;
        private double averageFeedback;
        private int minimumFeedback;
        private double minFeedbackDeltaPercent;
    }

    @Data
    public static class Summary {
        private int totalWorkouts;
        private int totalCoaches;
        private double averageRating;
    }
}