package com.company.recruitment.service.impl;

import com.company.recruitment.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendVerificationEmail(String to, String token) {
        log.info("Sending verification email to: {}", to);

        String subject = "Verify Your Email Address";
        String verificationLink = "http://localhost:4200/verify-email?token=" + token;

        String htmlContent = """
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                        <h2 style="color: #2c3e50;">Email Verification</h2>
                        <p>Thank you for registering with our Recruitment Management System.</p>
                        <p>Please click the button below to verify your email address:</p>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #3498db; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; font-size: 16px;">Verify Email</a>
                        </div>
                        <p>If the button doesn't work, you can copy and paste the following link into your browser:</p>
                        <p style="word-break: break-all; color: #3498db;">%s</p>
                        <p>If you did not create an account, please ignore this email.</p>
                        <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                        <p style="font-size: 12px; color: #999;">This is an automated email. Please do not reply.</p>
                    </div>
                </body>
                </html>
                """.formatted(verificationLink, verificationLink);

        sendHtmlEmail(to, subject, htmlContent);
    }

    @Override
    public void sendPasswordResetEmail(String to, String token) {
        log.info("Sending password reset email to: {}", to);

        String subject = "Reset Your Password";
        String resetLink = "http://localhost:4200/reset-password?token=" + token;

        String htmlContent = """
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                        <h2 style="color: #2c3e50;">Password Reset Request</h2>
                        <p>We received a request to reset your password.</p>
                        <p>Please click the button below to reset your password:</p>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #e74c3c; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; font-size: 16px;">Reset Password</a>
                        </div>
                        <p>If the button doesn't work, you can copy and paste the following link into your browser:</p>
                        <p style="word-break: break-all; color: #3498db;">%s</p>
                        <p>This link will expire in 1 hour.</p>
                        <p>If you did not request a password reset, please ignore this email.</p>
                        <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                        <p style="font-size: 12px; color: #999;">This is an automated email. Please do not reply.</p>
                    </div>
                </body>
                </html>
                """.formatted(resetLink, resetLink);

        sendHtmlEmail(to, subject, htmlContent);
    }

    @Override
    public void sendApplicationStatusEmail(String to, String candidateName, String jobTitle, String status) {
        log.info("Sending application status email to: {} for job: {}", to, jobTitle);

        String subject = "Application Status Update - " + jobTitle;

        String htmlContent = """
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                        <h2 style="color: #2c3e50;">Application Status Update</h2>
                        <p>Dear %s,</p>
                        <p>We would like to inform you that the status of your application for the position of <strong>%s</strong> has been updated.</p>
                        <div style="background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0;">
                            <p style="margin: 0;"><strong>Position:</strong> %s</p>
                            <p style="margin: 5px 0 0;"><strong>Status:</strong> %s</p>
                        </div>
                        <p>Please log in to your account for more details.</p>
                        <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                        <p style="font-size: 12px; color: #999;">This is an automated email. Please do not reply.</p>
                    </div>
                </body>
                </html>
                """.formatted(candidateName, jobTitle, jobTitle, status);

        sendHtmlEmail(to, subject, htmlContent);
    }

    @Override
    public void sendInterviewScheduledEmail(String to, String candidateName, String jobTitle, LocalDateTime scheduledAt, String interviewType) {
        log.info("Sending interview scheduled email to: {} for job: {}", to, jobTitle);

        String subject = "Interview Scheduled - " + jobTitle;
        String formattedDate = scheduledAt.format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy 'at' hh:mm a"));

        String htmlContent = """
                <html>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                    <div style="max-width: 600px; margin: 0 auto; padding: 20px;">
                        <h2 style="color: #2c3e50;">Interview Scheduled</h2>
                        <p>Dear %s,</p>
                        <p>We are pleased to inform you that an interview has been scheduled for the position of <strong>%s</strong>.</p>
                        <div style="background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0;">
                            <p style="margin: 0;"><strong>Position:</strong> %s</p>
                            <p style="margin: 5px 0 0;"><strong>Date & Time:</strong> %s</p>
                            <p style="margin: 5px 0 0;"><strong>Interview Type:</strong> %s</p>
                        </div>
                        <p>Please make sure to be available at the scheduled time. If you need to reschedule, please contact us as soon as possible.</p>
                        <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                        <p style="font-size: 12px; color: #999;">This is an automated email. Please do not reply.</p>
                    </div>
                </body>
                </html>
                """.formatted(candidateName, jobTitle, jobTitle, formattedDate, interviewType);

        sendHtmlEmail(to, subject, htmlContent);
    }

    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            javaMailSender.send(mimeMessage);
            log.info("Email sent successfully to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send email to: {}. Error: {}", to, e.getMessage());
        }
    }
}
