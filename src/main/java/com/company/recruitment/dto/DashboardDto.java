package com.company.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDto {

    private long totalJobs;

    private long activeJobs;

    private long totalApplications;

    private long hiredCount;

    private long rejectedCount;

    private Double averageTimeToHire;

    private Map<String, Long> stageDistribution;

    private List<ApplicationDto> recentApplications;
}
