package com.company.recruitment.controller;

import com.company.recruitment.dto.ApiResponse;
import com.company.recruitment.dto.DashboardDto;
import com.company.recruitment.service.DashboardService;
import com.company.recruitment.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Slf4j
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DashboardDto>> getAdminDashboard() {
        log.info("Fetching admin dashboard");
        DashboardDto response = dashboardService.getAdminDashboard();
        return ResponseEntity.ok(ApiResponse.success(response, "Admin dashboard fetched successfully"));
    }

    @GetMapping("/recruiter")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApiResponse<DashboardDto>> getRecruiterDashboard() {
        UUID recruiterId = SecurityUtil.getCurrentUserId();
        log.info("Fetching recruiter dashboard for user: {}", recruiterId);
        DashboardDto response = dashboardService.getRecruiterDashboard(recruiterId);
        return ResponseEntity.ok(ApiResponse.success(response, "Recruiter dashboard fetched successfully"));
    }
}
