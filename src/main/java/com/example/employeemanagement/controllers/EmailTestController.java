package com.example.employeemanagement.controllers;

import com.example.employeemanagement.requests.EmailTestRequest;
import com.example.employeemanagement.services.EmailService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
public class EmailTestController {

    private final EmailService emailService;

    public EmailTestController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/test")
    public ResponseEntity<Void> sendTestmail(@Valid @RequestBody EmailTestRequest request) {
        emailService.sendTestEmail(request.recipient());
        return ResponseEntity.noContent().build();
    }
}
