package com.cinema.resale;

import com.cinema.common.dto.PageResponse;
import com.cinema.resale.dto.BuyResaleRequest;
import com.cinema.resale.dto.ResaleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resale")
@RequiredArgsConstructor
public class ResaleController {

    private final ResaleService resaleService;

    @GetMapping
    public PageResponse<ResaleResponse> list(Pageable pageable) {
        return resaleService.list(pageable);
    }

    @PostMapping("/{id}/buy")
    @PreAuthorize("hasAnyRole('USER','STAFF','ADMIN')")
    public ResaleResponse buy(@PathVariable Long id, @Valid @RequestBody BuyResaleRequest request) {
        return resaleService.buy(id, request);
    }
}
