package com.lira.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateUserRequest(
        @NotBlank String employeeId,
        @NotBlank String name,
        @NotBlank @Email String email,
        String phone,
        @NotBlank String department,
        @NotBlank String role,
        @NotBlank String password
) {}
