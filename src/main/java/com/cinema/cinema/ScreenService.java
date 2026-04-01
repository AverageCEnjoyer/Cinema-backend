package com.cinema.cinema;

import com.cinema.cinema.dto.ScreenRequest;
import com.cinema.cinema.dto.ScreenResponse;
import com.cinema.common.dto.PageResponse;
import com.cinema.common.exception.ResourceNotFoundException;
import com.cinema.showing.Seat;
import com.cinema.showing.SeatRepository;
import com.cinema.showing.SeatType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final CinemaService cinemaService;
    private final CinemaMapper cinemaMapper;
    private final SeatRepository seatRepository;

    public PageResponse<ScreenResponse> list(Pageable pageable) {
        Page<ScreenResponse> page = screenRepository.findAll(pageable).map(cinemaMapper::toResponse);
        return PageResponse.from(page);
    }

    public Screen getEntity(Long id) {
        return screenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
    }

    @Transactional
    public ScreenResponse create(ScreenRequest request) {
        Screen screen = Screen.builder()
                .name(request.name())
                .totalSeats(request.totalSeats())
                .cinema(cinemaService.getEntity(request.cinemaId()))
                .build();
        Screen saved = screenRepository.save(screen);
        generateSeatsIfMissing(saved);
        return cinemaMapper.toResponse(saved);
    }

    @Transactional
    public ScreenResponse update(Long id, ScreenRequest request) {
        Screen screen = getEntity(id);
        screen.setName(request.name());
        screen.setTotalSeats(request.totalSeats());
        screen.setCinema(cinemaService.getEntity(request.cinemaId()));
        generateSeatsIfMissing(screen);
        return cinemaMapper.toResponse(screen);
    }

    @Transactional
    public void delete(Long id) {
        seatRepository.deleteByScreenId(id);
        screenRepository.delete(getEntity(id));
    }

    private void generateSeatsIfMissing(Screen screen) {
        if (seatRepository.countByScreenId(screen.getId()) > 0) {
            return;
        }
        int seatsPerRow = 10;
        for (int index = 0; index < screen.getTotalSeats(); index++) {
            int rowIndex = index / seatsPerRow;
            int seatNumber = (index % seatsPerRow) + 1;
            String row = String.valueOf((char) ('A' + rowIndex));
            SeatType type = rowIndex < 2 ? SeatType.VIP : SeatType.STANDARD;
            seatRepository.save(Seat.builder()
                    .screen(screen)
                    .row(row)
                    .number(seatNumber)
                    .type(type)
                    .build());
        }
    }
}
