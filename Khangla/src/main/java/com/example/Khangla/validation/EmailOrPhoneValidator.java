package com.example.Khangla.validation;


import com.example.Khangla.dto.RegisterRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EmailOrPhoneValidator implements ConstraintValidator<ValidEmailOrPhone, RegisterRequest> {

    @Override
    public boolean isValid(RegisterRequest value, ConstraintValidatorContext context) {
        if (value == null) return false;

        boolean hasEmail = value.getEmail() != null && !value.getEmail().isBlank();
        boolean hasPhone = value.getPhone() != null && !value.getPhone().isBlank();

        return hasEmail || hasPhone;
    }
}
