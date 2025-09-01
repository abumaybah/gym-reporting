package com.epam.gym.reporting.repository;

import com.epam.gym.reporting.model.Report;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import jakarta.annotation.PostConstruct;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Slf4j
public class ReportRepository {

    private final DynamoDbClient dynamoDbClient;
    private DynamoDbTable<Report> table;

    @Value("${spring.cloud.aws.dynamodb.reportsTable}")
    private String tableName;

    @PostConstruct
    public void init() {
        DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();

        this.table = enhancedClient.table(tableName, TableSchema.fromBean(Report.class));
    }

    public void save(Report report) {
        log.info("Saving report: {}", report.getReportId());
        table.putItem(report);
    }

    public Optional<Report> findByReportId(String reportId) {
        Key key = Key.builder()
                .partitionValue(reportId)
                .build();

        Report report = table.getItem(key);
        return Optional.ofNullable(report);
    }
}