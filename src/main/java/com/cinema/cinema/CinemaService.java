package com.cinema.cinema;

import com.cinema.cinema.dto.CinemaRequest;
import com.cinema.cinema.dto.CinemaResponse;
import com.cinema.common.dto.PageResponse;
import com.cinema.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CinemaService {

    private final CinemaRepository cinemaRepository;
    private final CinemaMapper cinemaMapper;

    public PageResponse<CinemaResponse> list(Pageable pageable) {
        Page<CinemaResponse> page = cinemaRepository.findAll(pageable).map(cinemaMapper::toResponse);
        return PageResponse.from(page);
    }

    public Cinema getEntity(Long id) {
        return cinemaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cinema not found"));
    }

    @Transactional
    public CinemaResponse create(CinemaRequest request) {
        Cinema cinema = Cinema.builder()
                .name(request.name())
                .city(request.city())
                .address(request.address())
                .phone(request.phone())
                .build();
        return cinemaMapper.toResponse(cinemaRepository.save(cinema));
    }

    @Transactional
    public CinemaResponse update(Long id, CinemaRequest request) {
        Cinema cinema = getEntity(id);
        cinema.setName(request.name());
        cinema.setCity(request.city());
        cinema.setAddress(request.address());
        cinema.setPhone(request.phone());
        return cinemaMapper.toResponse(cinema);
    }

    @Transactional
    public void delete(Long id) {
        cinemaRepository.delete(getEntity(id));
    }
}
