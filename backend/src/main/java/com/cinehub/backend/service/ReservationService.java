package com.cinehub.backend.service;

import com.cinehub.backend.dto.reservation.ReservationRequest;
import com.cinehub.backend.dto.reservation.ReservationResponse;
import com.cinehub.backend.dto.reservation.TicketResponse;

import java.util.List;

public interface ReservationService {

    ReservationResponse createReservation(String email, ReservationRequest request);

    List<ReservationResponse> getUserReservations(String email);

    List<ReservationResponse> getAllReservations();

    ReservationResponse cancelReservation(String email, Long reservationId);

    TicketResponse getTicket(String email, Long reservationId, boolean adminAccess);
}

