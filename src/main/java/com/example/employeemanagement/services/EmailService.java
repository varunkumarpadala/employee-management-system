package com.example.employeemanagement.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendTestEmail(String recipient) {

        log.info("Sending test email");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setFrom("ems@localhost");
        message.setSubject("Employee Management System Test");
        message.setText("This is a test email from our application.");

        mailSender.send(message);

        log.info("SMTP server accepted test email");
    }
}
