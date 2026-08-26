package com.lira.common.security;

import com.lira.common.exception.ApiException;
import com.lira.user.AppUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    public AppUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw ApiException.unauthorized("No authenticated user in context");
        }
        return principal.getUser();
    }

    public Long id() {
        return get().getId();
    }
}
