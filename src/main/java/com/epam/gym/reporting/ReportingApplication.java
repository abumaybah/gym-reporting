package com.epam.gym.reporting;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

@Slf4j
@SpringBootApplication
@EnableConfigurationProperties
@EnableScheduling
@EnableFeignClients
public class ReportingApplication {

	public static void main(String[] args) {
		// Set default profile if none specified
		System.setProperty("spring.profiles.default", "prod");

		SpringApplication app = new SpringApplication(ReportingApplication.class);

		// Run application
		ConfigurableApplicationContext context = app.run(args);

		// Log startup information
		logApplicationStartup(context);
	}

	private static void logApplicationStartup(ConfigurableApplicationContext context) {
		try {
			Environment env = context.getEnvironment();
			String protocol = "http";
			if (env.getProperty("server.ssl.key-store") != null) {
				protocol = "https";
			}

			String applicationName = env.getProperty("spring.application.name");
			String serverPort = env.getProperty("server.port");
			String contextPath = env.getProperty("server.servlet.context-path", "/");
			String hostAddress = InetAddress.getLocalHost().getHostAddress();
			String[] activeProfiles = env.getActiveProfiles();

			if (activeProfiles.length == 0) {
				activeProfiles = env.getDefaultProfiles();
			}

			log.info("\n----------------------------------------------------------\n\t" +
							"Application '{}' is running! Access URLs:\n\t" +
							"Local: \t\t{}://localhost:{}{}\n\t" +
							"External: \t{}://{}:{}{}\n\t" +
							"Swagger UI: \t{}://localhost:{}{}/swagger-ui.html\n\t" +
							"Health: \t{}://localhost:{}{}/actuator/health\n\t" +
							"Profile(s): \t{}\n" +
							"----------------------------------------------------------",
					applicationName,
					protocol, serverPort, contextPath,
					protocol, hostAddress, serverPort, contextPath,
					protocol, serverPort, contextPath,
					protocol, serverPort, contextPath,
					Arrays.toString(activeProfiles));

			// Log important configuration
			log.info("AWS Region: {}", env.getProperty("aws.region"));
			log.info("API Handler URL: {}", env.getProperty("api.handler.base-url"));
			log.info("Security Enabled: {}", env.getProperty("spring.security.enabled"));
			log.info("Scheduling Enabled: {}", env.getProperty("spring.task.scheduling.enabled"));

		} catch (UnknownHostException e) {
			log.error("Unable to determine host address", e);
		}
	}
}