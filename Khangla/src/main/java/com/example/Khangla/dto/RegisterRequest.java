package com.example.Khangla.dto;

import com.example.Khangla.validation.ValidEmailOrPhone;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@ValidEmailOrPhone
public class RegisterRequest {

    @Setter
    @Email(message = "Invalid email format")
    private String email;

    @Size(min = 8, max = 15, message = "Phone must be between 8 and 15 characters")
    private String phone;



    // Getters and setters

    // Getters and Setters
    @Setter
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @Setter
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;


    public RegisterRequest(String username, String email, String phone, String password) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }

}
