package com.lira.auth.dto;

import com.lira.user.UserDto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        UserDto user
) {}
