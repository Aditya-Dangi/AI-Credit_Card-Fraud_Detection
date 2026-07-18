package com.bank.frauddetection.controller;

import com.bank.frauddetection.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test")
public class EmailTestController {

    private final EmailService emailService;

    @GetMapping("/email")
    public String sendTestEmail() {

        emailService.sendEmail(
                "adityasinghdangi9899@gmail.com",
                "Spring Boot Email Test",
                "Congratulations! Your email service is working.");

        return "Email Sent Successfully";
    }
}
