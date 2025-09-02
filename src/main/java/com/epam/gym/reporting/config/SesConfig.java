package com.epam.gym.reporting.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ses.SesClient;

@Slf4j
@Configuration
public class SesConfig {

    @Value("${aws.region:eu-north-1}")
    private String awsRegion;

    @Bean
    @Profile({"prod", "!local & !dev"})
    public SesClient productionSesClient() {
        log.info("Configuring Production SES client for region: {}", awsRegion);

        return SesClient.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }
}