package com.cinehub.backend.service;

import com.cinehub.backend.dto.movie.ShowTimeRequest;
import com.cinehub.backend.dto.movie.ShowTimeResponse;
import com.cinehub.backend.dto.reservation.SeatLayoutResponse;

import java.time.LocalDate;
import java.util.List;

public interface ShowtimeService {

    List<ShowTimeResponse> getShowTimes(Long movieId, LocalDate showDate, String city);

    SeatLayoutResponse getSeatLayout(Long showTimeId);

    ShowTimeResponse createShowTime(ShowTimeRequest request);

    ShowTimeResponse updateShowTime(Long showTimeId, ShowTimeRequest request);

    void deleteShowTime(Long showTimeId);
}
