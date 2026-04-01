package com.cinema.common.util;

import com.cinema.auth.CustomUserPrincipal;
import com.cinema.common.exception.UnauthorizedException;
import com.cinema.user.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long currentUserId() {
        return principal().getId();
    }

    public static String currentUserEmail() {
        return principal().getUsername();
    }

    public static Role currentRole() {
        return principal().getRole();
    }

    public static CustomUserPrincipal principal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserPrincipal principal)) {
            throw new UnauthorizedException("Authentication required");
        }
        return principal;
    }
}
