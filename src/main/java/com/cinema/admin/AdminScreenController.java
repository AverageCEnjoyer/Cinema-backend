package com.cinema.admin;

import com.cinema.cinema.ScreenService;
import com.cinema.cinema.dto.ScreenRequest;
import com.cinema.cinema.dto.ScreenResponse;
import com.cinema.common.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/screens")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminScreenController {

    private final ScreenService screenService;

    @GetMapping
    public PageResponse<ScreenResponse> list(Pageable pageable) {
        return screenService.list(pageable);
    }

    @PostMapping
    public ScreenResponse create(@Valid @RequestBody ScreenRequest request) {
        return screenService.create(request);
    }

    @PutMapping("/{id}")
    public ScreenResponse update(@PathVariable Long id, @Valid @RequestBody ScreenRequest request) {
        return screenService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        screenService.delete(id);
    }
}
