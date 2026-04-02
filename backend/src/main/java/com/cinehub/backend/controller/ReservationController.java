package com.cinehub.backend.controller;

import com.cinehub.backend.dto.reservation.ReservationRequest;
import com.cinehub.backend.dto.reservation.ReservationResponse;
import com.cinehub.backend.dto.reservation.TicketResponse;
import com.cinehub.backend.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(@Valid @RequestBody ReservationRequest request,
                                                 Authentication authentication) {
        return reservationService.createReservation(authentication.getName(), request);
    }

    @GetMapping("/me")
    public List<ReservationResponse> getMyReservations(Authentication authentication) {
        return reservationService.getUserReservations(authentication.getName());
    }

    @DeleteMapping("/{reservationId}")
    public ReservationResponse cancelReservation(@PathVariable Long reservationId, Authentication authentication) {
        return reservationService.cancelReservation(authentication.getName(), reservationId);
    }

    @GetMapping("/{reservationId}/ticket")
    public TicketResponse getTicket(@PathVariable Long reservationId, Authentication authentication) {
        return reservationService.getTicket(authentication.getName(), reservationId, false);
    }
}

