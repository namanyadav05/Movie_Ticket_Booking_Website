package com.cinehub.backend.controller;

import com.cinehub.backend.dto.admin.UserRoleUpdateRequest;
import com.cinehub.backend.dto.admin.UserSummaryResponse;
import com.cinehub.backend.dto.report.DashboardSummaryResponse;
import com.cinehub.backend.dto.report.MovieRevenueReportResponse;
import com.cinehub.backend.dto.report.ShowtimeOccupancyReportResponse;
import com.cinehub.backend.dto.reservation.ReservationResponse;
import com.cinehub.backend.service.ReportService;
import com.cinehub.backend.service.ReservationService;
import com.cinehub.backend.service.UserManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminManagementController {

    private final UserManagementService userManagementService;
    private final ReservationService reservationService;
    private final ReportService reportService;

    @GetMapping("/users")
    public List<UserSummaryResponse> getUsers() {
        return userManagementService.getAllUsers();
    }

    @PatchMapping("/users/{userId}/role")
    public UserSummaryResponse updateRole(@PathVariable Long userId,
                                          @Valid @RequestBody UserRoleUpdateRequest request) {
        return userManagementService.updateRole(userId, request);
    }

    @GetMapping("/reservations")
    public List<ReservationResponse> getReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/reports/dashboard")
    public DashboardSummaryResponse getDashboard() {
        return reportService.getDashboardSummary();
    }

    @GetMapping("/reports/movies")
    public List<MovieRevenueReportResponse> getMovieReport() {
        return reportService.getMovieRevenueReport();
    }

    @GetMapping("/reports/showtimes")
    public List<ShowtimeOccupancyReportResponse> getShowtimeReport() {
        return reportService.getShowtimeOccupancyReport();
    }
}
