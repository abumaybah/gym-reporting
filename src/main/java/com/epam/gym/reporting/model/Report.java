package com.epam.gym.reporting.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class Report {

    private String reportId;
    private String reportDate;
    private String reportType;
    private String periodStart;
    private String periodEnd;
    private String status;
    private String generatedAt;
    private String s3Location;
    private Integer recordCount;

    @DynamoDbPartitionKey
    public String getReportId() {
        return reportId;
    }

    @DynamoDbSortKey
    public String getReportDate() {
        return reportDate;
    }
}