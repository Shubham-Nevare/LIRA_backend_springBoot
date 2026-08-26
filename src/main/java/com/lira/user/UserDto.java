package com.lira.user;

import java.time.LocalDate;
import java.util.List;

public record UserDto(
        Long id,
        String name,
        String email,
        String phone,
        String department,
        String role,
        String status,
        Double performance,
        String avatar,
        LocalDate joinedDate,
        List<Long> projectIds
) {}
