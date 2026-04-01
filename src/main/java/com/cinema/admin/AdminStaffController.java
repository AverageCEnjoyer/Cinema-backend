package com.cinema.admin;

import com.cinema.admin.dto.StaffAdminResponse;
import com.cinema.common.dto.PageResponse;
import com.cinema.staff.StaffAssignmentRepository;
import com.cinema.staff.StaffService;
import com.cinema.staff.dto.AssignmentRequest;
import com.cinema.staff.dto.AssignmentResponse;
import com.cinema.user.Role;
import com.cinema.user.User;
import com.cinema.user.UserRepository;
import com.cinema.user.UserService;
import com.cinema.user.dto.CreateStaffRequest;
import com.cinema.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/staff")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStaffController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final StaffService staffService;
    private final StaffAssignmentRepository staffAssignmentRepository;

    @PostMapping
    public UserResponse create(@Valid @RequestBody CreateStaffRequest request) {
        return userService.createStaff(request);
    }

    @DeleteMapping("/{id}")
    public void deactivate(@PathVariable Long id) {
        userService.deactivateStaff(id);
    }

    @PostMapping("/{id}/assign")
    public AssignmentResponse assign(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return staffService.assign(id, request);
    }

    @GetMapping
    public PageResponse<StaffAdminResponse> list(Pageable pageable) {
        Page<User> staffPage = userRepository.findByRole(Role.STAFF, pageable);
        Map<Long, List<AssignmentResponse>> assignmentsByStaffId = staffAssignmentRepository.findAll().stream()
                .map(assignment -> new AssignmentResponse(
                        assignment.getId(),
                        assignment.getStaff().getId(),
                        assignment.getStaff().getEmail(),
                        assignment.getCinema().getId(),
                        assignment.getCinema().getName(),
                        assignment.getTask(),
                        assignment.getShiftStart(),
                        assignment.getShiftEnd()
                ))
                .collect(Collectors.groupingBy(AssignmentResponse::staffId));

        Page<StaffAdminResponse> mapped = staffPage.map(staff -> new StaffAdminResponse(
                staff.getId(),
                staff.getName(),
                staff.getEmail(),
                staff.isActive(),
                assignmentsByStaffId.getOrDefault(staff.getId(), List.of())
        ));
        return PageResponse.from(mapped);
    }
}
