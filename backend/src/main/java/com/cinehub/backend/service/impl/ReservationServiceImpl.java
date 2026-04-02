package com.cinehub.backend.service.impl;

import com.cinehub.backend.dto.reservation.ReservationRequest;
import com.cinehub.backend.dto.reservation.ReservationResponse;
import com.cinehub.backend.dto.reservation.TicketResponse;
import com.cinehub.backend.exception.BadRequestException;
import com.cinehub.backend.exception.ConflictException;
import com.cinehub.backend.exception.ResourceNotFoundException;
import com.cinehub.backend.exception.UnauthorizedException;
import com.cinehub.backend.model.Reservation;
import com.cinehub.backend.model.ReservationSeat;
import com.cinehub.backend.model.ShowSeat;
import com.cinehub.backend.model.ShowTime;
import com.cinehub.backend.model.User;
import com.cinehub.backend.model.enums.PaymentStatus;
import com.cinehub.backend.model.enums.ReservationStatus;
import com.cinehub.backend.model.enums.SeatAvailabilityStatus;
import com.cinehub.backend.model.enums.ShowStatus;
import com.cinehub.backend.repository.ReservationRepository;
import com.cinehub.backend.repository.ShowSeatRepository;
import com.cinehub.backend.repository.ShowTimeRepository;
import com.cinehub.backend.repository.UserRepository;
import com.cinehub.backend.service.QrCodeService;
import com.cinehub.backend.service.ReservationService;
import com.cinehub.backend.util.BookingCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ShowTimeRepository showTimeRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final QrCodeService qrCodeService;

    @Value("${app.booking.cancellation-window-minutes:30}")
    private long cancellationWindowMinutes;

    @Override
    @Transactional
    public ReservationResponse createReservation(String email, ReservationRequest request) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ShowTime showTime = showTimeRepository.findDetailedById(request.showTimeId())
                .orElseThrow(() -> new ResourceNotFoundException("Showtime not found"));

        if (showTime.getStatus() == ShowStatus.CANCELLED) {
            throw new ConflictException("This showtime has been cancelled");
        }
        if (showTime.getStartsAt().isBefore(LocalDateTime.now())) {
            throw new ConflictException("This showtime has already started");
        }

        List<Long> seatIds = new LinkedHashSet<>(request.seatIds()).stream().toList();
        if (seatIds.size() != request.seatIds().size()) {
            throw new BadRequestException("Duplicate seats were selected");
        }

        List<ShowSeat> lockedSeats = showSeatRepository.findLockedSeatsForBooking(request.showTimeId(), seatIds);
        if (lockedSeats.size() != seatIds.size()) {
            throw new BadRequestException("One or more selected seats are invalid");
        }

        List<String> unavailableSeats = lockedSeats.stream()
                .filter(showSeat -> showSeat.getStatus() != SeatAvailabilityStatus.AVAILABLE)
                .map(showSeat -> showSeat.getSeat().getDisplayLabel())
                .sorted()
                .toList();
        if (!unavailableSeats.isEmpty()) {
            throw new ConflictException("These seats are no longer available: " + String.join(", ", unavailableSeats));
        }

        lockedSeats.forEach(showSeat -> showSeat.setStatus(SeatAvailabilityStatus.BOOKED));
        BigDecimal totalAmount = lockedSeats.stream()
                .map(ShowSeat::getBookedPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Reservation reservation = Reservation.builder()
                .bookingReference(BookingCodeGenerator.bookingReference())
                .ticketCode(BookingCodeGenerator.ticketCode())
                .user(user)
                .showTime(showTime)
                .status(ReservationStatus.BOOKED)
                .paymentStatus(PaymentStatus.PAID)
                .paymentMethod(request.paymentMethod().trim())
                .totalAmount(totalAmount)
                .reservedAt(LocalDateTime.now())
                .build();

        List<ReservationSeat> reservationSeats = lockedSeats.stream()
                .sorted(Comparator.comparing(showSeat -> showSeat.getSeat().getDisplayLabel()))
                .map(showSeat -> ReservationSeat.builder()
                        .reservation(reservation)
                        .showSeat(showSeat)
                        .seatLabel(showSeat.getSeat().getDisplayLabel())
                        .priceAtBooking(showSeat.getBookedPrice())
                        .build())
                .toList();
        reservation.setSeats(reservationSeats);

        Reservation savedReservation = reservationRepository.save(reservation);

        long totalSeats = showSeatRepository.countByShowTimeId(showTime.getId());
        long bookedSeats = showSeatRepository.countByShowTimeIdAndStatus(showTime.getId(), SeatAvailabilityStatus.BOOKED);
        if (bookedSeats >= totalSeats) {
            showTime.setStatus(ShowStatus.SOLD_OUT);
        }

        return toReservationResponse(savedReservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getUserReservations(String email) {
        return reservationRepository.findDetailedByUserEmail(email).stream()
                .map(this::toReservationResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAllDetailed().stream()
                .map(this::toReservationResponse)
                .toList();
    }

    @Override
    @Transactional
    public ReservationResponse cancelReservation(String email, Long reservationId) {
        Reservation reservation = reservationRepository.findDetailedById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (!reservation.getUser().getEmail().equalsIgnoreCase(email)) {
            throw new UnauthorizedException("You can only cancel your own reservations");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }
        if (!reservation.getShowTime().getStartsAt().isAfter(LocalDateTime.now().plusMinutes(cancellationWindowMinutes))) {
            throw new ConflictException("Reservations can only be cancelled before the cutoff window");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setPaymentStatus(PaymentStatus.REFUNDED);
        reservation.setCancelledAt(LocalDateTime.now());
        reservation.getSeats().forEach(seat -> seat.getShowSeat().setStatus(SeatAvailabilityStatus.AVAILABLE));
        if (reservation.getShowTime().getStatus() != ShowStatus.CANCELLED) {
            reservation.getShowTime().setStatus(ShowStatus.SCHEDULED);
        }

        return toReservationResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public TicketResponse getTicket(String email, Long reservationId, boolean adminAccess) {
        Reservation reservation = reservationRepository.findDetailedById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (!adminAccess && !reservation.getUser().getEmail().equalsIgnoreCase(email)) {
            throw new UnauthorizedException("You can only access your own tickets");
        }

        List<String> seats = reservation.getSeats().stream()
                .map(ReservationSeat::getSeatLabel)
                .sorted()
                .toList();
        String qrValue = buildTicketQrValue(reservation, seats);

        return new TicketResponse(
                reservation.getBookingReference(),
                reservation.getTicketCode(),
                reservation.getShowTime().getMovie().getTitle(),
                reservation.getShowTime().getAuditorium().getTheatre().getName(),
                reservation.getShowTime().getAuditorium().getTheatre().getAddress(),
                reservation.getShowTime().getAuditorium().getName(),
                reservation.getShowTime().getStartsAt(),
                seats,
                reservation.getTotalAmount(),
                reservation.getPaymentMethod(),
                reservation.getPaymentStatus(),
                qrValue,
                qrCodeService.generateDataUrl(qrValue)
        );
    }

    private ReservationResponse toReservationResponse(Reservation reservation) {
        List<String> seats = reservation.getSeats().stream()
                .map(ReservationSeat::getSeatLabel)
                .sorted()
                .toList();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getBookingReference(),
                reservation.getTicketCode(),
                reservation.getShowTime().getMovie().getTitle(),
                reservation.getShowTime().getMovie().getPosterUrl(),
                reservation.getShowTime().getAuditorium().getTheatre().getName(),
                reservation.getShowTime().getAuditorium().getName(),
                reservation.getShowTime().getStartsAt(),
                reservation.getStatus(),
                reservation.getPaymentStatus(),
                reservation.getPaymentMethod(),
                reservation.getTotalAmount(),
                seats,
                reservation.getReservedAt()
        );
    }

    private String buildTicketQrValue(Reservation reservation, List<String> seats) {
        return String.join(
                "|",
                "CINEHUB",
                reservation.getBookingReference(),
                reservation.getTicketCode(),
                reservation.getShowTime().getMovie().getTitle(),
                reservation.getShowTime().getStartsAt().toString(),
                reservation.getShowTime().getAuditorium().getTheatre().getName(),
                reservation.getShowTime().getAuditorium().getName(),
                String.join(",", seats)
        );
    }
}
