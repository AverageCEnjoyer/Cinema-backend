package com.cinema.user;

import com.cinema.common.dto.PageResponse;
import com.cinema.common.exception.ResourceNotFoundException;
import com.cinema.user.dto.CreateStaffRequest;
import com.cinema.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResponse<UserResponse> listUsers(Pageable pageable) {
        Page<UserResponse> page = userRepository.findAll(pageable).map(userMapper::toResponse);
        return PageResponse.from(page);
    }

    public PageResponse<UserResponse> listStaff(Pageable pageable) {
        Page<UserResponse> page = userRepository.findByRole(Role.STAFF, pageable).map(userMapper::toResponse);
        return PageResponse.from(page);
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public UserResponse getResponse(Long id) {
        return userMapper.toResponse(getById(id));
    }

    @Transactional
    public UserResponse updateRole(Long id, Role role) {
        User user = getById(id);
        user.setRole(role);
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse createStaff(CreateStaffRequest request) {
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.STAFF)
                .active(true)
                .build();
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void deactivateStaff(Long id) {
        User user = getById(id);
        user.setActive(false);
    }
}
