package com.example.Khangla.service;

import com.example.Khangla.entity.OtpToken;
import com.example.Khangla.repository.OtpTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpService {

    @Autowired
    private OtpTokenRepository otpTokenRepository;

    @Autowired
    private EmailService emailService;

    @Value("${otp.expiration:300000}") // 5 minutes default
    private long otpExpirationMs;

    @Value("${otp.length:6}")
    private int otpLength;

    private final SecureRandom random = new SecureRandom();

    public String generateAndSendOtp(String email) {
        // Generate OTP
        String otpCode = generateOtpCode();
        
        // Calculate expiration time
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(otpExpirationMs / 1000);
        
        // Save OTP to database
        OtpToken otpToken = new OtpToken(email, otpCode, expiresAt);
        otpTokenRepository.save(otpToken);
        
        // Send email asynchronously
        emailService.sendOtpEmail(email, otpCode);
        
        return otpCode;
    }

    public boolean verifyOtp(String email, String otpCode) {
        Optional<OtpToken> tokenOpt = otpTokenRepository
            .findByEmailAndOtpCodeAndIsUsedFalse(email, otpCode);
        
        if (tokenOpt.isEmpty()) {
            return false;
        }
        
        OtpToken token = tokenOpt.get();
        
        // Check if token is expired
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            return false;
        }
        
        // Mark token as used
        token.setIsUsed(true);
        otpTokenRepository.save(token);
        
        // Mark all other tokens for this email as used
        otpTokenRepository.markAllTokensAsUsedForEmail(email);
        
        return true;
    }

    private String generateOtpCode() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    // Clean up expired tokens every hour
    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredTokens() {
        otpTokenRepository.deleteExpiredTokens(LocalDateTime.now());
    }
}
