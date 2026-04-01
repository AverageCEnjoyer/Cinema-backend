package com.cinema.admin;

import com.cinema.common.dto.PageResponse;
import com.cinema.showing.ShowingService;
import com.cinema.showing.dto.ShowingRequest;
import com.cinema.showing.dto.ShowingResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/showings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminShowingController {

    private final ShowingService showingService;

    @GetMapping
    public PageResponse<ShowingResponse> list(Pageable pageable) {
        return showingService.listAll(pageable);
    }

    @PostMapping
    public ShowingResponse create(@Valid @RequestBody ShowingRequest request) {
        return showingService.create(request);
    }

    @PutMapping("/{id}")
    public ShowingResponse update(@PathVariable Long id, @Valid @RequestBody ShowingRequest request) {
        return showingService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        showingService.delete(id);
    }
}
