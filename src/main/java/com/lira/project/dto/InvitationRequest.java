package com.lira.project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record InvitationRequest(
        @NotBlank @Email String email,
        @NotBlank String role,
        String department
) {}
