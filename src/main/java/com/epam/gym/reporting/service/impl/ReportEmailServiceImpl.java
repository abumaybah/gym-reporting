package com.epam.gym.reporting.service.impl;

import com.epam.gym.reporting.repository.AdminRepository;
import com.epam.gym.reporting.service.ReportEmailService;
import com.epam.gym.reporting.service.S3StorageService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportEmailServiceImpl implements ReportEmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final AdminRepository adminRepository;
    private final S3StorageService s3StorageService;

    @Value("${spring.mail.from}")
    private String fromEmail;

    @Override
    public int sendReportsToAdmins(String excelKey, String csvKey) {
        log.info("Sending reports to admins");

        // Get admin emails
        List<String> adminEmails = adminRepository.findAllAdminEmails();

        if (adminEmails.isEmpty()) {
            log.warn("No admin emails found");
            return 0;
        }

        // Download reports from S3
        byte[] excelData = s3StorageService.downloadFile(excelKey);
        byte[] csvData = s3StorageService.downloadFile(csvKey);

        int sentCount = 0;
        for (String email : adminEmails) {
            try {
                sendEmailWithAttachments(email, excelData, csvData);
                sentCount++;
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", email, e.getMessage());
            }
        }

        log.info("Sent {} emails successfully", sentCount);
        return sentCount;
    }

    private void sendEmailWithAttachments(String toEmail, byte[] excelData, byte[] csvData) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("Weekly Gym Reports - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        // Create email body using Thymeleaf template
        Context context = new Context();
        context.setVariable("reportDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        context.setVariable("recipientEmail", toEmail);
        String htmlContent = templateEngine.process("email/weekly-report", context);
        helper.setText(htmlContent, true);

        // Add attachments
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        helper.addAttachment("gym_report_" + timestamp + ".xlsx",
                new ByteArrayResource(excelData));
        helper.addAttachment("gym_report_" + timestamp + ".csv",
                new ByteArrayResource(csvData));

        mailSender.send(message);
    }
}