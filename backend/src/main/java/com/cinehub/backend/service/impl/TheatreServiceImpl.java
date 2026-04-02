package com.cinehub.backend.service.impl;

import com.cinehub.backend.dto.admin.AuditoriumRequest;
import com.cinehub.backend.dto.admin.TheatreRequest;
import com.cinehub.backend.dto.movie.AuditoriumSummaryResponse;
import com.cinehub.backend.dto.movie.TheatreResponse;
import com.cinehub.backend.exception.BadRequestException;
import com.cinehub.backend.exception.ConflictException;
import com.cinehub.backend.exception.ResourceNotFoundException;
import com.cinehub.backend.model.Auditorium;
import com.cinehub.backend.model.Seat;
import com.cinehub.backend.model.Theatre;
import com.cinehub.backend.model.enums.SeatType;
import com.cinehub.backend.repository.ShowTimeRepository;
import com.cinehub.backend.repository.TheatreRepository;
import com.cinehub.backend.service.TheatreService;
import com.cinehub.backend.util.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TheatreServiceImpl implements TheatreService {

    private final TheatreRepository theatreRepository;
    private final ShowTimeRepository showTimeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TheatreResponse> getTheatres(BigDecimal latitude, BigDecimal longitude) {
        return theatreRepository.findAll().stream()
                .map(theatre -> toTheatreResponse(theatre, latitude, longitude))
                .sorted(buildTheatreComparator())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getCities() {
        return theatreRepository.findDistinctCities();
    }

    @Override
    @Transactional
    public TheatreResponse createTheatre(TheatreRequest request) {
        Theatre theatre = Theatre.builder()
                .name(request.name().trim())
                .city(request.city().trim())
                .area(blankToNull(request.area()))
                .address(request.address().trim())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .build();

        theatre.setAuditoriums(buildAuditoriums(theatre, request.auditoriums()));
        Theatre saved = theatreRepository.save(theatre);
        return toTheatreResponse(saved, null, null);
    }

    @Override
    @Transactional
    public TheatreResponse updateTheatre(Long theatreId, TheatreRequest request) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));

        theatre.setName(request.name().trim());
        theatre.setCity(request.city().trim());
        theatre.setArea(blankToNull(request.area()));
        theatre.setAddress(request.address().trim());
        theatre.setLatitude(request.latitude());
        theatre.setLongitude(request.longitude());

        boolean hasShows = showTimeRepository.existsByAuditoriumTheatreId(theatreId);
        if (hasShows && !matchesExistingLayout(theatre, request.auditoriums())) {
            throw new BadRequestException("Theatre layout cannot be changed after showtimes are created. Update the theatre metadata only.");
        }

        if (!hasShows) {
            theatre.getAuditoriums().clear();
            theatre.getAuditoriums().addAll(buildAuditoriums(theatre, request.auditoriums()));
        }

        Theatre saved = theatreRepository.save(theatre);
        return toTheatreResponse(saved, null, null);
    }

    @Override
    @Transactional
    public void deleteTheatre(Long theatreId) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));

        if (showTimeRepository.existsByAuditoriumTheatreId(theatreId)) {
            throw new ConflictException("Delete the theatre's showtimes before deleting the theatre");
        }

        theatreRepository.delete(theatre);
    }

    private List<Auditorium> buildAuditoriums(Theatre theatre, List<AuditoriumRequest> requests) {
        List<Auditorium> auditoriums = new ArrayList<>();
        for (AuditoriumRequest request : requests) {
            Auditorium auditorium = Auditorium.builder()
                    .theatre(theatre)
                    .name(request.name().trim())
                    .rowsCount(request.rowsCount())
                    .seatsPerRow(request.seatsPerRow())
                    .build();
            auditorium.setSeats(buildSeats(auditorium, request.rowsCount(), request.seatsPerRow()));
            auditoriums.add(auditorium);
        }
        return auditoriums;
    }

    private List<Seat> buildSeats(Auditorium auditorium, int rowsCount, int seatsPerRow) {
        List<Seat> seats = new ArrayList<>();
        for (int rowIndex = 0; rowIndex < rowsCount; rowIndex++) {
            String rowLabel = String.valueOf((char) ('A' + rowIndex));
            SeatType seatType = resolveSeatType(rowIndex, rowsCount);
            BigDecimal multiplier = seatMultiplier(seatType);
            for (int seatNumber = 1; seatNumber <= seatsPerRow; seatNumber++) {
                seats.add(Seat.builder()
                        .auditorium(auditorium)
                        .rowLabel(rowLabel)
                        .seatNumber(seatNumber)
                        .displayLabel(rowLabel + seatNumber)
                        .seatType(seatType)
                        .priceMultiplier(multiplier)
                        .build());
            }
        }
        return seats;
    }

    private SeatType resolveSeatType(int rowIndex, int totalRows) {
        if (rowIndex >= totalRows - 1) {
            return SeatType.RECLINER;
        }
        if (rowIndex >= totalRows - 3) {
            return SeatType.PREMIUM;
        }
        return SeatType.REGULAR;
    }

    private BigDecimal seatMultiplier(SeatType seatType) {
        return switch (seatType) {
            case REGULAR -> BigDecimal.valueOf(1.00);
            case PREMIUM -> BigDecimal.valueOf(1.25);
            case RECLINER -> BigDecimal.valueOf(1.75);
        };
    }

    private boolean matchesExistingLayout(Theatre theatre, List<AuditoriumRequest> requests) {
        if (theatre.getAuditoriums().size() != requests.size()) {
            return false;
        }

        List<Auditorium> existing = theatre.getAuditoriums().stream()
                .sorted(Comparator.comparing(Auditorium::getName))
                .toList();
        List<AuditoriumRequest> incoming = requests.stream()
                .sorted(Comparator.comparing(AuditoriumRequest::name))
                .toList();

        for (int index = 0; index < existing.size(); index++) {
            Auditorium left = existing.get(index);
            AuditoriumRequest right = incoming.get(index);
            if (!left.getName().equalsIgnoreCase(right.name())
                    || !left.getRowsCount().equals(right.rowsCount())
                    || !left.getSeatsPerRow().equals(right.seatsPerRow())) {
                return false;
            }
        }
        return true;
    }

    private TheatreResponse toTheatreResponse(Theatre theatre, BigDecimal latitude, BigDecimal longitude) {
        return new TheatreResponse(
                theatre.getId(),
                theatre.getName(),
                theatre.getCity(),
                theatre.getArea(),
                theatre.getAddress(),
                theatre.getLatitude(),
                theatre.getLongitude(),
                DistanceCalculator.haversine(latitude, longitude, theatre.getLatitude(), theatre.getLongitude()),
                theatre.getAuditoriums().stream()
                        .sorted(Comparator.comparing(Auditorium::getName))
                        .map(auditorium -> new AuditoriumSummaryResponse(
                                auditorium.getId(),
                                auditorium.getName(),
                                auditorium.getRowsCount(),
                                auditorium.getSeatsPerRow()
                        ))
                        .toList()
        );
    }

    private Comparator<TheatreResponse> buildTheatreComparator() {
        return Comparator
                .comparing(TheatreResponse::distanceKm, Comparator.nullsLast(Double::compareTo))
                .thenComparing(TheatreResponse::name, String.CASE_INSENSITIVE_ORDER);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
