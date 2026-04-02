package com.cinehub.backend.service;

import com.cinehub.backend.dto.admin.TheatreRequest;
import com.cinehub.backend.dto.movie.TheatreResponse;

import java.math.BigDecimal;
import java.util.List;

public interface TheatreService {

    List<TheatreResponse> getTheatres(BigDecimal latitude, BigDecimal longitude);

    List<String> getCities();

    TheatreResponse createTheatre(TheatreRequest request);

    TheatreResponse updateTheatre(Long theatreId, TheatreRequest request);

    void deleteTheatre(Long theatreId);
}

