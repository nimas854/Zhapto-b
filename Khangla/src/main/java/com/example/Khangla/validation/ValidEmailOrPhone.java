package com.example.Khangla.validation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = EmailOrPhoneValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmailOrPhone {

    String message() default "Either email or phone must be provided";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

