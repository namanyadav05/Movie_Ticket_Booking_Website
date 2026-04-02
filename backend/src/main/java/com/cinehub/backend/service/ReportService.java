package com.cinehub.backend.service;

import com.cinehub.backend.dto.report.DashboardSummaryResponse;
import com.cinehub.backend.dto.report.MovieRevenueReportResponse;
import com.cinehub.backend.dto.report.ShowtimeOccupancyReportResponse;

import java.util.List;

public interface ReportService {

    DashboardSummaryResponse getDashboardSummary();

    List<MovieRevenueReportResponse> getMovieRevenueReport();

    List<ShowtimeOccupancyReportResponse> getShowtimeOccupancyReport();
}

