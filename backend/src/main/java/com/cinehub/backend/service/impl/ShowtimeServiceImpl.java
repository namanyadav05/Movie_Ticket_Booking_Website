package com.cinehub.backend.service.impl;

import com.cinehub.backend.dto.movie.ShowTimeRequest;
import com.cinehub.backend.dto.movie.ShowTimeResponse;
import com.cinehub.backend.dto.reservation.SeatInfoResponse;
import com.cinehub.backend.dto.reservation.SeatLayoutResponse;
import com.cinehub.backend.dto.reservation.SeatRowResponse;
import com.cinehub.backend.exception.ConflictException;
import com.cinehub.backend.exception.ResourceNotFoundException;
import com.cinehub.backend.model.Auditorium;
import com.cinehub.backend.model.Movie;
import com.cinehub.backend.model.Seat;
import com.cinehub.backend.model.ShowSeat;
import com.cinehub.backend.model.ShowTime;
import com.cinehub.backend.model.enums.ReservationStatus;
import com.cinehub.backend.model.enums.SeatAvailabilityStatus;
import com.cinehub.backend.model.enums.ShowStatus;
import com.cinehub.backend.repository.AuditoriumRepository;
import com.cinehub.backend.repository.MovieRepository;
import com.cinehub.backend.repository.ReservationRepository;
import com.cinehub.backend.repository.SeatRepository;
import com.cinehub.backend.repository.ShowSeatRepository;
import com.cinehub.backend.repository.ShowTimeRepository;
import com.cinehub.backend.service.ShowtimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ShowtimeServiceImpl implements ShowtimeService {

    private final ShowTimeRepository showTimeRepository;
    private final MovieRepository movieRepository;
    private final AuditoriumRepository auditoriumRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final ReservationRepository reservationRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ShowTimeResponse> getShowTimes(Long movieId, LocalDate showDate, String city) {
        LocalDate targetDate = showDate == null ? LocalDate.now() : showDate;
        return showTimeRepository.findCatalogShows(targetDate, city, movieId).stream()
                .map(this::toShowTimeResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SeatLayoutResponse getSeatLayout(Long showTimeId) {
        ShowTime showTime = showTimeRepository.findDetailedById(showTimeId)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found"));
        List<ShowSeat> showSeats = showSeatRepository.findSeatLayoutByShowTimeId(showTimeId);

        Map<String, List<SeatInfoResponse>> rows = new LinkedHashMap<>();
        BigDecimal priceFrom = null;
        long bookedSeats = 0;

        for (ShowSeat showSeat : showSeats) {
            rows.computeIfAbsent(showSeat.getSeat().getRowLabel(), key -> new ArrayList<>())
                    .add(new SeatInfoResponse(
                            showSeat.getId(),
                            showSeat.getSeat().getDisplayLabel(),
                            showSeat.getSeat().getSeatType(),
                            showSeat.getStatus(),
                            showSeat.getBookedPrice()
                    ));
            if (showSeat.getStatus() == SeatAvailabilityStatus.BOOKED) {
                bookedSeats++;
            }
            if (priceFrom == null || showSeat.getBookedPrice().compareTo(priceFrom) < 0) {
                priceFrom = showSeat.getBookedPrice();
            }
        }

        return new SeatLayoutResponse(
                showTime.getId(),
                showTime.getMovie().getTitle(),
                showTime.getAuditorium().getTheatre().getName(),
                showTime.getAuditorium().getName(),
                showTime.getStartsAt(),
                (long) showSeats.size(),
                bookedSeats,
                showSeats.size() - bookedSeats,
                priceFrom == null ? BigDecimal.ZERO : priceFrom,
                rows.entrySet().stream().map(entry -> new SeatRowResponse(entry.getKey(), entry.getValue())).toList()
        );
    }

    @Override
    @Transactional
    public ShowTimeResponse createShowTime(ShowTimeRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        Auditorium auditorium = auditoriumRepository.findById(request.auditoriumId())
                .orElseThrow(() -> new ResourceNotFoundException("Auditorium not found"));

        if (!movie.isActive()) {
            throw new ConflictException("Activate the movie before scheduling showtimes");
        }

        LocalDateTime endTime = request.startsAt().plusMinutes(movie.getDurationMinutes());
        if (showTimeRepository.existsConflictingShow(auditorium.getId(), request.startsAt(), endTime, null)) {
            throw new ConflictException("This auditorium already has a conflicting showtime");
        }

        ShowTime showTime = ShowTime.builder()
                .movie(movie)
                .auditorium(auditorium)
                .startsAt(request.startsAt())
                .endsAt(endTime)
                .showDate(request.startsAt().toLocalDate())
                .basePrice(request.basePrice().setScale(2, RoundingMode.HALF_UP))
                .status(ShowStatus.SCHEDULED)
                .build();

        ShowTime savedShow = showTimeRepository.save(showTime);
        createShowSeats(savedShow, auditorium, savedShow.getBasePrice());
        return toShowTimeResponse(savedShow);
    }

    @Override
    @Transactional
    public ShowTimeResponse updateShowTime(Long showTimeId, ShowTimeRequest request) {
        ShowTime showTime = showTimeRepository.findDetailedById(showTimeId)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found"));

        if (showTime.getStartsAt().isBefore(LocalDateTime.now())) {
            throw new ConflictException("Past or ongoing showtimes cannot be updated");
        }
        if (reservationRepository.existsByShowTimeIdAndStatus(showTimeId, ReservationStatus.BOOKED)) {
            throw new ConflictException("Showtimes with booked reservations cannot be updated");
        }

        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        Auditorium auditorium = auditoriumRepository.findById(request.auditoriumId())
                .orElseThrow(() -> new ResourceNotFoundException("Auditorium not found"));
        LocalDateTime endTime = request.startsAt().plusMinutes(movie.getDurationMinutes());

        if (showTimeRepository.existsConflictingShow(auditorium.getId(), request.startsAt(), endTime, showTimeId)) {
            throw new ConflictException("This auditorium already has a conflicting showtime");
        }

        showSeatRepository.deleteAll(showSeatRepository.findSeatLayoutByShowTimeId(showTimeId));

        showTime.setMovie(movie);
        showTime.setAuditorium(auditorium);
        showTime.setStartsAt(request.startsAt());
        showTime.setEndsAt(endTime);
        showTime.setShowDate(request.startsAt().toLocalDate());
        showTime.setBasePrice(request.basePrice().setScale(2, RoundingMode.HALF_UP));
        showTime.setStatus(ShowStatus.SCHEDULED);

        ShowTime savedShow = showTimeRepository.save(showTime);
        createShowSeats(savedShow, auditorium, savedShow.getBasePrice());
        return toShowTimeResponse(savedShow);
    }

    @Override
    @Transactional
    public void deleteShowTime(Long showTimeId) {
        ShowTime showTime = showTimeRepository.findById(showTimeId)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found"));

        if (reservationRepository.existsByShowTimeIdAndStatus(showTimeId, ReservationStatus.BOOKED)) {
            throw new ConflictException("Showtimes with booked reservations cannot be deleted");
        }

        showTimeRepository.delete(showTime);
    }

    private void createShowSeats(ShowTime showTime, Auditorium auditorium, BigDecimal basePrice) {
        List<Seat> seats = seatRepository.findByAuditoriumIdOrderByRowLabelAscSeatNumberAsc(auditorium.getId());
        List<ShowSeat> showSeats = seats.stream()
                .map(seat -> ShowSeat.builder()
                        .showTime(showTime)
                        .seat(seat)
                        .status(SeatAvailabilityStatus.AVAILABLE)
                        .bookedPrice(basePrice.multiply(seat.getPriceMultiplier()).setScale(2, RoundingMode.HALF_UP))
                        .build())
                .toList();
        showSeatRepository.saveAll(showSeats);
    }

    private ShowTimeResponse toShowTimeResponse(ShowTime showTime) {
        long totalSeats = (long) showTime.getAuditorium().getRowsCount() * showTime.getAuditorium().getSeatsPerRow();
        long bookedSeats = showSeatRepository.countByShowTimeIdAndStatus(showTime.getId(), SeatAvailabilityStatus.BOOKED);
        return new ShowTimeResponse(
                showTime.getId(),
                showTime.getStartsAt(),
                showTime.getEndsAt(),
                showTime.getShowDate(),
                showTime.getBasePrice(),
                showTime.getAuditorium().getTheatre().getName(),
                showTime.getAuditorium().getTheatre().getCity(),
                showTime.getAuditorium().getTheatre().getArea(),
                showTime.getAuditorium().getName(),
                totalSeats,
                bookedSeats
        );
    }
}
