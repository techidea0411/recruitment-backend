package com.company.recruitment.service;

import com.company.recruitment.dto.DashboardDto;

import java.util.UUID;

public interface DashboardService {

    DashboardDto getAdminDashboard();

    DashboardDto getRecruiterDashboard(UUID recruiterId);
}
