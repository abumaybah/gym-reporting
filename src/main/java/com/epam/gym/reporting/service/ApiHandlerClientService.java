package com.epam.gym.reporting.service;

import com.epam.gym.reporting.dto.api.*;
import java.util.List;

public interface ApiHandlerClientService {
    List<UserDTO> getAllUsers();
    List<CoachDTO> getAllCoaches();
    List<WorkoutDTO> getWorkoutsByDateRange(String startDate, String endDate);
    List<FeedbackDTO> getFeedbacksByDateRange(String startDate, String endDate);
}
