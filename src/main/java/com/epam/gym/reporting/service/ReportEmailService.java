package com.epam.gym.reporting.service;

public interface ReportEmailService {
    int sendReportsToAdmins(String excelKey, String csvKey);
}
