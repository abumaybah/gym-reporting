package com.epam.gym.reporting.dto.api;

import lombok.Data;

@Data
public class WorkoutDTO {
    private String id;
    private String clientId;
    private String coachId;
    private String dateTime;
    private String activityType;
    private String workoutState;
}