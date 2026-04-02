package com.cinehub.backend.repository;

import com.cinehub.backend.model.ShowTime;
import com.cinehub.backend.model.enums.ShowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShowTimeRepository extends JpaRepository<ShowTime, Long> {

    @Query("""
            select distinct st from ShowTime st
            join fetch st.movie m
            join fetch st.auditorium a
            join fetch a.theatre t
            where st.showDate = :showDate
            and st.status <> com.cinehub.backend.model.enums.ShowStatus.CANCELLED
            and (:city is null or lower(t.city) = lower(:city))
            and (:movieId is null or m.id = :movieId)
            order by st.startsAt asc
            """)
    List<ShowTime> findCatalogShows(LocalDate showDate, String city, Long movieId);

    @Query("""
            select st from ShowTime st
            join fetch st.movie
            join fetch st.auditorium a
            join fetch a.theatre
            where st.id = :showTimeId
            """)
    Optional<ShowTime> findDetailedById(Long showTimeId);

    @Query("""
            select (count(st) > 0) from ShowTime st
            where st.auditorium.id = :auditoriumId
            and st.status <> com.cinehub.backend.model.enums.ShowStatus.CANCELLED
            and st.startsAt < :endTime
            and st.endsAt > :startTime
            and (:excludeId is null or st.id <> :excludeId)
            """)
    boolean existsConflictingShow(Long auditoriumId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId);

    long countByStatusAndStartsAtAfter(ShowStatus status, LocalDateTime startsAt);

    List<ShowTime> findByMovieIdOrderByStartsAtAsc(Long movieId);

    boolean existsByAuditoriumTheatreId(Long theatreId);
}
