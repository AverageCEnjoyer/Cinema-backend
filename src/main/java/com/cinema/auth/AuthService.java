package com.cinema.auth;

import com.cinema.auth.dto.AuthResponse;
import com.cinema.auth.dto.LoginRequest;
import com.cinema.auth.dto.RegisterRequest;
import com.cinema.common.exception.ConflictException;
import com.cinema.common.exception.UnauthorizedException;
import com.cinema.user.Role;
import com.cinema.user.User;
import com.cinema.user.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;
    private final CustomUserDetailsService customUserDetailsService;

    @Value("${app.cookie.secure:false}")
    private boolean secureCookie;

    @Transactional
    public AuthResponse register(RegisterRequest request, HttpServletResponse response) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already in use");
        }
        User user = userRepository.save(User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .active(true)
                .build());
        return issueTokens(user, response);
    }

    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        User user = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        return issueTokens(user, response);
    }

    public AuthResponse refresh(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null || !jwtService.isRefreshToken(refreshToken)) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        CustomUserPrincipal principal = (CustomUserPrincipal) customUserDetailsService
                .loadUserByUsername(jwtService.extractUsername(refreshToken));
        if (!jwtService.isValid(refreshToken, principal)) {
            throw new UnauthorizedException("Expired refresh token");
        }
        User user = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        return issueTokens(user, response);
    }

    public void logout(String accessToken, HttpServletResponse response) {
        if (accessToken != null && accessToken.startsWith("Bearer ")) {
            tokenBlacklistService.blacklist(accessToken.substring(7));
        }
        Cookie cookie = new Cookie("refresh_token", "");
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie);
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private AuthResponse issueTokens(User user, HttpServletResponse response) {
        CustomUserPrincipal principal = new CustomUserPrincipal(user);
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);

        Cookie cookie = new Cookie("refresh_token", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookie);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(cookie);

        return new AuthResponse(
                accessToken,
                15 * 60L,
                refreshToken,
                7 * 24 * 60 * 60L,
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }
}
