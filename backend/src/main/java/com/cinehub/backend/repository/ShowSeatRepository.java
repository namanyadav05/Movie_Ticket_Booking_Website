package com.cinehub.backend.repository;

import com.cinehub.backend.model.ShowSeat;
import com.cinehub.backend.model.enums.SeatAvailabilityStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    @Query("""
            select ss from ShowSeat ss
            join fetch ss.seat s
            where ss.showTime.id = :showTimeId
            order by s.rowLabel, s.seatNumber
            """)
    List<ShowSeat> findSeatLayoutByShowTimeId(Long showTimeId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select ss from ShowSeat ss
            where ss.showTime.id = :showTimeId
            and ss.id in :seatIds
            """)
    List<ShowSeat> findLockedSeatsForBooking(Long showTimeId, List<Long> seatIds);

    long countByShowTimeId(Long showTimeId);

    long countByShowTimeIdAndStatus(Long showTimeId, SeatAvailabilityStatus status);

    long countByStatus(SeatAvailabilityStatus status);
}

