package com.epam.gym.reporting.service.impl;

import com.epam.gym.reporting.dto.api.*;
import com.epam.gym.reporting.service.ApiHandlerClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiHandlerClientServiceImpl implements ApiHandlerClientService {

    private final RestTemplate restTemplate;

    @Value("${api.handler.base-url}")
    private String apiHandlerBaseUrl;

    @Value("${api.handler.api-key:not-needed-locally}")
    private String apiKey;

    @Override
    public List<UserDTO> getAllUsers() {
        String url = apiHandlerBaseUrl + "/internal/users";

        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );

            List<UserDTO> users = new ArrayList<>();
            if (response.getBody() != null) {
                for (Map<String, Object> userData : response.getBody()) {
                    UserDTO user = new UserDTO();
                    user.setId(getStringValue(userData, "id"));
                    user.setEmail(getStringValue(userData, "email"));
                    user.setFirstName(getStringValue(userData, "firstName"));
                    user.setLastName(getStringValue(userData, "lastName"));
                    user.setRole(getStringValue(userData, "role"));
                    users.add(user);
                }
            }
            return users;
        } catch (Exception e) {
            log.error("Error fetching users", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<CoachDTO> getAllCoaches() {
        String url = apiHandlerBaseUrl + "/internal/users/coaches";

        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );

            List<CoachDTO> coaches = new ArrayList<>();
            if (response.getBody() != null) {
                for (Map<String, Object> coachData : response.getBody()) {
                    CoachDTO coach = new CoachDTO();
                    coach.setId(getStringValue(coachData, "id"));
                    coach.setName(getStringValue(coachData, "name"));
                    coach.setEmail(getStringValue(coachData, "email"));
                    coach.setImageUrl(getStringValue(coachData, "imageUrl"));
                    coach.setMotivationPitch(getStringValue(coachData, "motivationPitch"));
                    coach.setSummary(getStringValue(coachData, "summary"));
                    coaches.add(coach);
                }
            }

            log.info("Fetched {} coaches", coaches.size());
            return coaches;
        } catch (Exception e) {
            log.error("Error fetching coaches", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<WorkoutDTO> getWorkoutsByDateRange(String startDate, String endDate) {
        String url = apiHandlerBaseUrl + "/internal/workouts?startDate=" + startDate + "&endDate=" + endDate;

        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );

            List<WorkoutDTO> workouts = new ArrayList<>();
            if (response.getBody() != null) {
                for (Map<String, Object> workoutData : response.getBody()) {
                    WorkoutDTO workout = new WorkoutDTO();
                    workout.setId(getStringValue(workoutData, "id"));
                    workout.setClientId(getStringValue(workoutData, "clientId"));
                    workout.setCoachId(getStringValue(workoutData, "coachId"));
                    workout.setDateTime(getStringValue(workoutData, "dateTime"));

                    // Map status to workoutState
                    String status = getStringValue(workoutData, "status");
                    workout.setWorkoutState(status != null ? status : "COMPLETED");

                    // Map type to activityType
                    String type = getStringValue(workoutData, "type");
                    workout.setActivityType(type != null ? type : "GENERAL");

                    // Only add workouts with valid coach IDs
                    if (workout.getCoachId() != null && !workout.getCoachId().isEmpty()) {
                        workouts.add(workout);
                    }
                }
            }

            log.info("Fetched {} workouts", workouts.size());
            return workouts;
        } catch (Exception e) {
            log.error("Error fetching workouts", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<FeedbackDTO> getFeedbacksByDateRange(String startDate, String endDate) {
        // Note: Using general feedbacks endpoint, date filtering will be done in service if needed
        String url = apiHandlerBaseUrl + "/internal/feedbacks";

        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );

            List<FeedbackDTO> feedbacks = new ArrayList<>();
            if (response.getBody() != null) {
                for (Map<String, Object> feedbackData : response.getBody()) {
                    FeedbackDTO feedback = new FeedbackDTO();
                    feedback.setId(getStringValue(feedbackData, "id"));
                    feedback.setWorkoutId(getStringValue(feedbackData, "workoutId"));
                    feedback.setClientId(getStringValue(feedbackData, "clientId"));
                    feedback.setCoachId(getStringValue(feedbackData, "coachId"));

                    // Handle rating - convert from int to String
                    Object ratingObj = feedbackData.get("rating");
                    if (ratingObj != null) {
                        feedback.setRating(String.valueOf(ratingObj));
                    } else {
                        feedback.setRating("0");
                    }

                    feedback.setComment(getStringValue(feedbackData, "comment"));
                    feedback.setCreatedAt(getStringValue(feedbackData, "createdAt"));

                    // Only add feedbacks with valid coach IDs
                    if (feedback.getCoachId() != null && !feedback.getCoachId().isEmpty()) {
                        feedbacks.add(feedback);
                    }
                }
            }

            log.info("Fetched {} feedbacks", feedbacks.size());
            return feedbacks;
        } catch (Exception e) {
            log.error("Error fetching feedbacks", e);
            return new ArrayList<>();
        }
    }

    private String getStringValue(Map<String, Object> data, String key) {
        Object value = data.get(key);
        return value != null ? value.toString() : null;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (apiKey != null && !apiKey.isEmpty() && !"not-needed-locally".equals(apiKey)) {
            headers.set("X-API-Key", apiKey);
        }
        return headers;
    }
}