package com.epam.gym.reporting.dto.api;

import lombok.Data;

@Data
public class FeedbackDTO {
    private String id;
    private String workoutId;
    private String clientId;
    private String coachId;
    private String rating;
    private String comment;
    private String createdAt;
}