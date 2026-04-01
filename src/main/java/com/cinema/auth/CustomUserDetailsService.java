package com.cinema.auth;

import com.cinema.common.exception.ResourceNotFoundException;
import com.cinema.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return userRepository.findByEmail(username)
                .map(CustomUserPrincipal::new)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
