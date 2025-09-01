package com.epam.gym.reporting.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
@Slf4j
public class AdminRepository {

    private final DynamoDbClient dynamoDbClient;

    @Value("${spring.cloud.aws.dynamodb.adminsTable}")
    private String tableName;

    public List<String> findAllAdminEmails() {
        log.info("Fetching all admin emails from DynamoDB");
        List<String> emails = new ArrayList<>();

        ScanRequest scanRequest = ScanRequest.builder()
                .tableName(tableName)
                .build();

        ScanResponse response = dynamoDbClient.scan(scanRequest);

        for (Map<String, AttributeValue> item : response.items()) {
            if (item.containsKey("email")) {
                String email = item.get("email").s();
                if (email != null && !email.isEmpty()) {
                    emails.add(email);
                }
            }
        }

        log.info("Found {} admin emails", emails.size());
        return emails;
    }
}