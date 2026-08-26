package com.lira.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank String employeeId,
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String role,
        @NotBlank String password,
        @NotBlank String confirmPassword,
        String captcha
) {}
