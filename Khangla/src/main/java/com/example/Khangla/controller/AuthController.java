package com.example.Khangla.controller;

import com.example.Khangla.dto.*;
import com.example.Khangla.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Object>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            Map<String, Object> result = authService.register(request);

            if ((Boolean) result.get("success")) {
                return ResponseEntity.ok(ApiResponse.success(
                        (String) result.get("message"),
                        result
                ));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error(
                        (String) result.get("message")
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Registration failed: " + e.getMessage())
            );
        }
    }
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Object>> verifyOtp(@Valid @RequestBody OtpVerificationRequest request) {
        try {
            Map<String, Object> result = authService.verifyOtp(request.getEmail(), request.getOtpCode());
            
            if ((Boolean) result.get("success")) {
                return ResponseEntity.ok(ApiResponse.success(
                    (String) result.get("message"), 
                    result
                ));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error(
                    (String) result.get("message")
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                ApiResponse.error("OTP verification failed: " + e.getMessage())
            );
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> result = authService.login(request);

            if (Boolean.TRUE.equals(result.get("success"))) {
                response.put("success", true);
                response.put("message", result.get("message"));
                response.put("data", result);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", result.get("message"));
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Login failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }


    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Object>> resendOtp(@RequestParam String email) {
        try {
            Map<String, Object> result = authService.resendOtp(email);
            
            if ((Boolean) result.get("success")) {
                return ResponseEntity.ok(ApiResponse.success(
                    (String) result.get("message")
                ));
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error(
                    (String) result.get("message")
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                ApiResponse.error("Resend OTP failed: " + e.getMessage())
            );
        }
    }
}
