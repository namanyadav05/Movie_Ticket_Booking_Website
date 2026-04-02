package com.cinehub.backend.service.impl;

import com.cinehub.backend.dto.report.DashboardSummaryResponse;
import com.cinehub.backend.dto.report.MovieRevenueReportResponse;
import com.cinehub.backend.dto.report.ShowtimeOccupancyReportResponse;
import com.cinehub.backend.model.Reservation;
import com.cinehub.backend.model.ShowTime;
import com.cinehub.backend.model.enums.ReservationStatus;
import com.cinehub.backend.model.enums.SeatAvailabilityStatus;
import com.cinehub.backend.model.enums.ShowStatus;
import com.cinehub.backend.repository.MovieRepository;
import com.cinehub.backend.repository.ReservationRepository;
import com.cinehub.backend.repository.ShowSeatRepository;
import com.cinehub.backend.repository.ShowTimeRepository;
import com.cinehub.backend.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReservationRepository reservationRepository;
    private final ShowSeatRepository showSeatRepository;
    private final ShowTimeRepository showTimeRepository;
    private final MovieRepository movieRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        long totalReservations = reservationRepository.countByStatusWithin(ReservationStatus.BOOKED, null, null);
        long ticketsSold = reservationRepository.countBookedSeatsWithin(null, null);
        BigDecimal totalRevenue = reservationRepository.sumRevenueWithin(null, null);
        long totalCapacity = showSeatRepository.count();
        double occupancyRate = totalCapacity == 0 ? 0.0 : (ticketsSold * 100.0) / totalCapacity;

        return new DashboardSummaryResponse(
                totalReservations,
                ticketsSold,
                totalRevenue,
                totalCapacity,
                Math.round(occupancyRate * 10.0) / 10.0,
                movieRepository.countByActiveTrue(),
                showTimeRepository.countByStatusAndStartsAtAfter(ShowStatus.SCHEDULED, LocalDateTime.now())
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieRevenueReportResponse> getMovieRevenueReport() {
        Map<Long, MovieAccumulator> stats = new LinkedHashMap<>();
        for (Reservation reservation : reservationRepository.findAllDetailed()) {
            if (reservation.getStatus() != ReservationStatus.BOOKED) {
                continue;
            }
            Long movieId = reservation.getShowTime().getMovie().getId();
            MovieAccumulator accumulator = stats.computeIfAbsent(movieId, key ->
                    new MovieAccumulator(movieId, reservation.getShowTime().getMovie().getTitle()));
            accumulator.reservationCount++;
            accumulator.seatsBooked += reservation.getSeats().size();
            accumulator.revenue = accumulator.revenue.add(reservation.getTotalAmount());
        }

        return stats.values().stream()
                .map(accumulator -> new MovieRevenueReportResponse(
                        accumulator.movieId,
                        accumulator.movieTitle,
                        accumulator.reservationCount,
                        accumulator.seatsBooked,
                        accumulator.revenue
                ))
                .sorted(Comparator.comparing(MovieRevenueReportResponse::revenue).reversed())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeOccupancyReportResponse> getShowtimeOccupancyReport() {
        Map<Long, BigDecimal> revenueByShowtime = new LinkedHashMap<>();
        for (Reservation reservation : reservationRepository.findAllDetailed()) {
            if (reservation.getStatus() != ReservationStatus.BOOKED) {
                continue;
            }
            revenueByShowtime.merge(
                    reservation.getShowTime().getId(),
                    reservation.getTotalAmount(),
                    BigDecimal::add
            );
        }

        return showTimeRepository.findAll().stream()
                .sorted(Comparator.comparing(ShowTime::getStartsAt))
                .map(showTime -> {
                    long totalSeats = (long) showTime.getAuditorium().getRowsCount() * showTime.getAuditorium().getSeatsPerRow();
                    long bookedSeats = showSeatRepository.countByShowTimeIdAndStatus(showTime.getId(), SeatAvailabilityStatus.BOOKED);
                    double occupancyRate = totalSeats == 0 ? 0.0 : (bookedSeats * 100.0) / totalSeats;
                    return new ShowtimeOccupancyReportResponse(
                            showTime.getId(),
                            showTime.getMovie().getTitle(),
                            showTime.getAuditorium().getTheatre().getName(),
                            showTime.getAuditorium().getName(),
                            showTime.getStartsAt(),
                            totalSeats,
                            bookedSeats,
                            Math.round(occupancyRate * 10.0) / 10.0,
                            revenueByShowtime.getOrDefault(showTime.getId(), BigDecimal.ZERO)
                    );
                })
                .toList();
    }

    private static class MovieAccumulator {
        private final Long movieId;
        private final String movieTitle;
        private long reservationCount;
        private long seatsBooked;
        private BigDecimal revenue = BigDecimal.ZERO;

        private MovieAccumulator(Long movieId, String movieTitle) {
            this.movieId = movieId;
            this.movieTitle = movieTitle;
        }
    }
}

