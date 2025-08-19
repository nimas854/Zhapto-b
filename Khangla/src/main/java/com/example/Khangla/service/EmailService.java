package com.example.Khangla.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendOtpEmail(String toEmail, String otpCode) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Email Verification - OTP Code");
        message.setText(
            "Dear User,\n\n" +
            "Your OTP code for email verification is: " + otpCode + "\n\n" +
            "This code will expire in 5 minutes.\n\n" +
            "If you didn't request this code, please ignore this email.\n\n" +
            "Best regards,\n" +
            "Your App Team"
        );
        
        mailSender.send(message);
    }

    @Async
    public void sendWelcomeEmail(String toEmail, String username) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Welcome to Our Platform!");
        message.setText(
            "Dear " + username + ",\n\n" +
            "Welcome to our platform! Your email has been successfully verified.\n\n" +
            "You can now enjoy all the features of our application.\n\n" +
            "Best regards,\n" +
            "Your App Team"
        );
        
        mailSender.send(message);
    }
}
