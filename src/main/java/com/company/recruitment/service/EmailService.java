package com.company.recruitment.service;

import java.time.LocalDateTime;

public interface EmailService {

    void sendVerificationEmail(String to, String token);

    void sendPasswordResetEmail(String to, String token);

    void sendApplicationStatusEmail(String to, String candidateName, String jobTitle, String status);

    void sendInterviewScheduledEmail(String to, String candidateName, String jobTitle, LocalDateTime scheduledAt, String interviewType);
}
