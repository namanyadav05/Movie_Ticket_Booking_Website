package com.cinehub.backend.controller;

import com.cinehub.backend.dto.movie.ShowTimeRequest;
import com.cinehub.backend.dto.movie.ShowTimeResponse;
import com.cinehub.backend.service.ShowtimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/showtimes")
@RequiredArgsConstructor
public class AdminShowtimeController {

    private final ShowtimeService showtimeService;

    @GetMapping
    public List<ShowTimeResponse> getShowtimes(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return showtimeService.getShowTimes(movieId, date, city);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShowTimeResponse createShowtime(@Valid @RequestBody ShowTimeRequest request) {
        return showtimeService.createShowTime(request);
    }

    @PutMapping("/{showTimeId}")
    public ShowTimeResponse updateShowtime(@PathVariable Long showTimeId, @Valid @RequestBody ShowTimeRequest request) {
        return showtimeService.updateShowTime(showTimeId, request);
    }

    @DeleteMapping("/{showTimeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteShowtime(@PathVariable Long showTimeId) {
        showtimeService.deleteShowTime(showTimeId);
    }
}
