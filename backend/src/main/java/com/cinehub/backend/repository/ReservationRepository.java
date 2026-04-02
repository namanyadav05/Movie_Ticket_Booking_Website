package com.cinehub.backend.repository;

import com.cinehub.backend.model.Reservation;
import com.cinehub.backend.model.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByShowTimeIdAndStatus(Long showTimeId, ReservationStatus status);

    @Query("""
            select distinct r from Reservation r
            join fetch r.showTime st
            join fetch st.movie
            join fetch st.auditorium a
            join fetch a.theatre
            left join fetch r.seats rs
            left join fetch rs.showSeat
            where lower(r.user.email) = lower(:email)
            order by r.reservedAt desc
            """)
    List<Reservation> findDetailedByUserEmail(String email);

    @Query("""
            select distinct r from Reservation r
            join fetch r.user
            join fetch r.showTime st
            join fetch st.movie
            join fetch st.auditorium a
            join fetch a.theatre
            left join fetch r.seats rs
            left join fetch rs.showSeat
            order by r.reservedAt desc
            """)
    List<Reservation> findAllDetailed();

    @Query("""
            select distinct r from Reservation r
            join fetch r.user
            join fetch r.showTime st
            join fetch st.movie
            join fetch st.auditorium a
            join fetch a.theatre
            left join fetch r.seats rs
            left join fetch rs.showSeat
            where r.id = :reservationId
            """)
    Optional<Reservation> findDetailedById(Long reservationId);

    @Query("""
            select count(r) from Reservation r
            where r.status = :status
            and (:from is null or r.reservedAt >= :from)
            and (:to is null or r.reservedAt <= :to)
            """)
    long countByStatusWithin(ReservationStatus status, LocalDateTime from, LocalDateTime to);

    @Query("""
            select coalesce(sum(r.totalAmount), 0) from Reservation r
            where r.status = com.cinehub.backend.model.enums.ReservationStatus.BOOKED
            and (:from is null or r.reservedAt >= :from)
            and (:to is null or r.reservedAt <= :to)
            """)
    BigDecimal sumRevenueWithin(LocalDateTime from, LocalDateTime to);

    @Query("""
            select count(rs) from ReservationSeat rs
            join rs.reservation r
            where r.status = com.cinehub.backend.model.enums.ReservationStatus.BOOKED
            and (:from is null or r.reservedAt >= :from)
            and (:to is null or r.reservedAt <= :to)
            """)
    long countBookedSeatsWithin(LocalDateTime from, LocalDateTime to);
}
