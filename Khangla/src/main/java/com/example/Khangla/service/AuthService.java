package com.example.Khangla.service;

import com.example.Khangla.dto.LoginRequest;
import com.example.Khangla.dto.RegisterRequest;
import com.example.Khangla.entity.User;
import com.example.Khangla.repository.UserRepository;
import com.example.Khangla.util.JwtUtil;
import org.apache.commons.validator.routines.EmailValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OtpService otpService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private WebSocketNotificationService webSocketService;

    public Map<String, Object> register(RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        // Validate email format
        if (!EmailValidator.getInstance().isValid(request.getEmail())) {
            response.put("success", false);
            response.put("message", "Invalid email format");
            return response;
        }
        
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            response.put("success", false);
            response.put("message", "Email already registered");
            return response;
        }
        
        if (userRepository.existsByUsername(request.getUsername())) {
            response.put("success", false);
            response.put("message", "Username already taken");
            return response;
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setIsVerified(false);
        
        userRepository.save(user);
        
        // Generate and send OTP
        String otpCode = otpService.generateAndSendOtp(request.getEmail());
        
        // Send real-time notification
        webSocketService.sendNotificationToUser(request.getEmail(), 
            "OTP sent to your email. Please verify to complete registration.");
        
        response.put("success", true);
        response.put("message", "Registration successful. Please check your email for OTP verification.");
        response.put("email", request.getEmail());
        
        return response;
    }

    public Map<String, Object> verifyOtp(String email, String otpCode) {
        Map<String, Object> response = new HashMap<>();
        
        if (otpService.verifyOtp(email, otpCode)) {
            // Update user verification status
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setIsVerified(true);
                userRepository.save(user);
                
                // Send welcome email
                emailService.sendWelcomeEmail(email, user.getUsername());
                
                // Send real-time notification
                webSocketService.sendNotificationToUser(email, 
                    "Email verified successfully! Welcome to our platform.");
                
                response.put("success", true);
                response.put("message", "Email verified successfully");
                response.put("user", getUserInfo(user));
            } else {
                response.put("success", false);
                response.put("message", "User not found");
            }
        } else {
            response.put("success", false);
            response.put("message", "Invalid or expired OTP");
        }
        
        return response;
    }

    public Map<String, Object> login(LoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return response;
        }
        
        User user = userOpt.get();
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return response;
        }
        
        if (!user.getIsVerified()) {
            response.put("success", false);
            response.put("message", "Please verify your email first");
            return response;
        }
        
        if (!user.getIsActive()) {
            response.put("success", false);
            response.put("message", "Account is deactivated");
            return response;
        }
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());
        
        // Send real-time notification
        webSocketService.sendNotificationToUser(request.getEmail(), 
            "Successfully logged in!");
        
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("token", token);
        response.put("user", getUserInfo(user));
        
        return response;
    }

    public Map<String, Object> resendOtp(String email) {
        Map<String, Object> response = new HashMap<>();
        
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }
        
        User user = userOpt.get();
        if (user.getIsVerified()) {
            response.put("success", false);
            response.put("message", "Email already verified");
            return response;
        }
        
        // Generate and send new OTP
        String otpCode = otpService.generateAndSendOtp(email);
        
        // Send real-time notification
        webSocketService.sendNotificationToUser(email, 
            "New OTP sent to your email.");
        
        response.put("success", true);
        response.put("message", "OTP resent successfully");
        
        return response;
    }

    private Map<String, Object> getUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("isVerified", user.getIsVerified());
        userInfo.put("createdAt", user.getCreatedAt());
        return userInfo;
    }
}
