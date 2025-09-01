package com.epam.gym.reporting.dto.api;

import lombok.Data;

@Data
public class CoachDTO {
    private String id;
    private String name;
    private String email;
    private String imageUrl;
    private String motivationPitch;
    private String summary;
}