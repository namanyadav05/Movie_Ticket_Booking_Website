package com.cinehub.backend.controller;

import com.cinehub.backend.dto.admin.TheatreRequest;
import com.cinehub.backend.dto.movie.TheatreResponse;
import com.cinehub.backend.service.TheatreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/theatres")
@RequiredArgsConstructor
public class AdminTheatreController {

    private final TheatreService theatreService;

    @GetMapping
    public List<TheatreResponse> getTheatres() {
        return theatreService.getTheatres(null, null);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TheatreResponse createTheatre(@Valid @RequestBody TheatreRequest request) {
        return theatreService.createTheatre(request);
    }

    @PutMapping("/{theatreId}")
    public TheatreResponse updateTheatre(@PathVariable Long theatreId, @Valid @RequestBody TheatreRequest request) {
        return theatreService.updateTheatre(theatreId, request);
    }

    @DeleteMapping("/{theatreId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTheatre(@PathVariable Long theatreId) {
        theatreService.deleteTheatre(theatreId);
    }
}

