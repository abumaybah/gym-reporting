package com.epam.gym.reporting.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final RestTemplate restTemplate;

    @Value("${api.handler.base-url}")
    private String apiHandlerBaseUrl;

    @Value("${api.handler.api-key}")
    private String apiKey;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);

        try {
            // Call API handler to get user details
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-API-Key", apiKey);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiHandlerBaseUrl + "/users/email/" + email,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            if (response.getBody() == null || response.getBody().isEmpty()) {
                throw new UsernameNotFoundException("User not found: " + email);
            }

            Map<String, Object> userMap = response.getBody();
            String id = (String) userMap.get("id");
            String password = (String) userMap.get("password");
            String role = (String) userMap.get("role");

            return new UserDetailsImpl(id, email, password, role);

        } catch (Exception e) {
            log.error("Error loading user by username: {}", email, e);
            throw new UsernameNotFoundException("User not found: " + email);
        }
    }
}