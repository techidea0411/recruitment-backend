package com.company.recruitment.service.impl;

import com.company.recruitment.dto.ApplicationDto;
import com.company.recruitment.dto.DashboardDto;
import com.company.recruitment.entity.Application;
import com.company.recruitment.entity.Job;
import com.company.recruitment.enums.ApplicationStage;
import com.company.recruitment.enums.JobStatus;
import com.company.recruitment.mapper.ApplicationMapper;
import com.company.recruitment.repository.ApplicationRepository;
import com.company.recruitment.repository.JobRepository;
import com.company.recruitment.repository.UserRepository;
import com.company.recruitment.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@Slf4j
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final ApplicationMapper applicationMapper;

    @Override
    public DashboardDto getAdminDashboard() {
        log.debug("Building admin dashboard");

        long totalJobs = jobRepository.count();
        long activeJobs = jobRepository.countByStatus(JobStatus.PUBLISHED);
        long totalApplications = applicationRepository.count();
        long hiredCount = applicationRepository.countByStage(ApplicationStage.HIRED);
        long rejectedCount = applicationRepository.countByStage(ApplicationStage.REJECTED);

        // Stage distribution
        Map<String, Long> stageDistribution = new LinkedHashMap<>();
        for (ApplicationStage stage : ApplicationStage.values()) {
            long count = applicationRepository.countByStage(stage);
            stageDistribution.put(stage.name(), count);
        }

        // Recent applications
        Page<Application> recentApplicationsPage = applicationRepository.findAll(
                PageRequest.of(0, 10, Sort.by("createdAt").descending())
        );
        List<ApplicationDto> recentApplications = recentApplicationsPage.getContent().stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());

        // Average time to hire
        Double averageTimeToHire = applicationRepository.averageTimeToHire();
        if (averageTimeToHire == null) {
            averageTimeToHire = 0.0;
        }

        DashboardDto dashboard = DashboardDto.builder()
                .totalJobs(totalJobs)
                .activeJobs(activeJobs)
                .totalApplications(totalApplications)
                .hiredCount(hiredCount)
                .rejectedCount(rejectedCount)
                .stageDistribution(stageDistribution)
                .recentApplications(recentApplications)
                .averageTimeToHire(averageTimeToHire)
                .build();

        log.info("Admin dashboard built successfully");
        return dashboard;
    }

    @Override
    public DashboardDto getRecruiterDashboard(UUID recruiterId) {
        log.debug("Building recruiter dashboard for recruiter ID: {}", recruiterId);

        // Total jobs for the recruiter
        Page<Job> recruiterJobs = jobRepository.findByRecruiterId(
                recruiterId, PageRequest.of(0, Integer.MAX_VALUE)
        );
        long totalJobs = recruiterJobs.getTotalElements();
        long activeJobs = recruiterJobs.getContent().stream()
                .filter(job -> job.getStatus() == JobStatus.PUBLISHED)
                .count();

        // Total applications for the recruiter's jobs
        long totalApplications = applicationRepository.countByJobRecruiterId(recruiterId);

        // Stage distribution for the recruiter
        Map<String, Long> stageDistribution = new LinkedHashMap<>();
        List<Object[]> stageCounts = applicationRepository.countByStageForRecruiter(recruiterId);
        // Initialize all stages with 0
        for (ApplicationStage stage : ApplicationStage.values()) {
            stageDistribution.put(stage.name(), 0L);
        }
        // Override with actual counts
        for (Object[] row : stageCounts) {
            ApplicationStage stage = (ApplicationStage) row[0];
            Long count = (Long) row[1];
            stageDistribution.put(stage.name(), count);
        }

        long hiredCount = stageDistribution.getOrDefault(ApplicationStage.HIRED.name(), 0L);
        long rejectedCount = stageDistribution.getOrDefault(ApplicationStage.REJECTED.name(), 0L);

        // Recent applications for the recruiter's jobs
        Page<Application> recentApplicationsPage = applicationRepository.findByJobRecruiterId(
                recruiterId,
                PageRequest.of(0, 10, Sort.by("createdAt").descending())
        );
        List<ApplicationDto> recentApplications = recentApplicationsPage.getContent().stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());

        DashboardDto dashboard = DashboardDto.builder()
                .totalJobs(totalJobs)
                .activeJobs(activeJobs)
                .totalApplications(totalApplications)
                .hiredCount(hiredCount)
                .rejectedCount(rejectedCount)
                .stageDistribution(stageDistribution)
                .recentApplications(recentApplications)
                .averageTimeToHire(null)
                .build();

        log.info("Recruiter dashboard built successfully for recruiter ID: {}", recruiterId);
        return dashboard;
    }
}
