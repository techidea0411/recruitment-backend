package com.company.recruitment.dto;

import com.company.recruitment.enums.EmploymentType;
import com.company.recruitment.enums.ExperienceLevel;
import com.company.recruitment.enums.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDto {

    private UUID id;

    private String title;

    private String department;

    private String location;

    private EmploymentType employmentType;

    private BigDecimal salaryMin;

    private BigDecimal salaryMax;

    private String description;

    private String requiredSkills;

    private ExperienceLevel experienceLevel;

    private JobStatus status;

    private LocalDate deadline;

    private String recruiterName;

    private UUID recruiterId;

    private int applicationCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
