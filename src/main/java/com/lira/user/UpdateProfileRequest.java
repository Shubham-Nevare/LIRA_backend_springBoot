package com.lira.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(max = 120) String name,
        @Email String email,
        @Size(max = 20) String phone,
        @Size(max = 80) String department
) {}
