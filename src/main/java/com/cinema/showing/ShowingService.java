package com.cinema.showing;

import com.cinema.booking.BookingRepository;
import com.cinema.booking.BookingStatus;
import com.cinema.cinema.ScreenService;
import com.cinema.common.dto.PageResponse;
import com.cinema.common.exception.ResourceNotFoundException;
import com.cinema.movie.MovieService;
import com.cinema.showing.dto.SeatResponse;
import com.cinema.showing.dto.ShowingRequest;
import com.cinema.showing.dto.ShowingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ShowingService {

    private final ShowingRepository showingRepository;
    private final SeatRepository seatRepository;
    private final ScreenService screenService;
    private final MovieService movieService;
    private final ShowingMapper showingMapper;
    private final BookingRepository bookingRepository;

    public PageResponse<ShowingResponse> listByCinema(Long cinemaId, Pageable pageable) {
        Page<ShowingResponse> page = showingRepository.findByScreenCinemaId(cinemaId, pageable).map(showingMapper::toResponse);
        return PageResponse.from(page);
    }

    public PageResponse<ShowingResponse> listAll(Pageable pageable) {
        Page<ShowingResponse> page = showingRepository.findAll(pageable).map(showingMapper::toResponse);
        return PageResponse.from(page);
    }

    public Showing getEntity(Long id) {
        return showingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Showing not found"));
    }

    public List<SeatResponse> listAvailableSeats(Long showingId) {
        Showing showing = getEntity(showingId);
        List<Seat> seats = seatRepository.findByScreenIdOrderByRowAscNumberAsc(showing.getScreen().getId());
        Set<Long> occupiedSeatIds = bookingRepository.findSeatIdsByShowingAndStatuses(showingId,
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.RESALE));
        return seats.stream()
                .map(seat -> new SeatResponse(seat.getId(), seat.getRow(), seat.getNumber(), seat.getType(),
                        !occupiedSeatIds.contains(seat.getId())))
                .toList();
    }

    @Transactional
    public ShowingResponse create(ShowingRequest request) {
        Showing showing = Showing.builder()
                .movie(movieService.getEntity(request.movieId()))
                .screen(screenService.getEntity(request.screenId()))
                .startTime(request.startTime())
                .endTime(request.endTime())
                .pricePerSeat(request.pricePerSeat())
                .status(request.status())
                .build();
        return showingMapper.toResponse(showingRepository.save(showing));
    }

    @Transactional
    public ShowingResponse update(Long id, ShowingRequest request) {
        Showing showing = getEntity(id);
        showing.setMovie(movieService.getEntity(request.movieId()));
        showing.setScreen(screenService.getEntity(request.screenId()));
        showing.setStartTime(request.startTime());
        showing.setEndTime(request.endTime());
        showing.setPricePerSeat(request.pricePerSeat());
        showing.setStatus(request.status());
        return showingMapper.toResponse(showing);
    }

    @Transactional
    public void delete(Long id) {
        showingRepository.delete(getEntity(id));
    }
}
