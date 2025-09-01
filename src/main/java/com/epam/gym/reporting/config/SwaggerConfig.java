package com.epam.gym.reporting.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Gym Reporting Service API")
                        .version("1.0")
                        .description("Reporting microservice for gym management system")
                        .contact(new Contact()
                                .name("Your Team")
                                .email("team@gym.com")));
    }
}