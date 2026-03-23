package com.company.recruitment.dto;

import com.company.recruitment.enums.ApplicationStage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDto {

    private UUID id;

    private UUID jobId;

    private String jobTitle;

    private UUID candidateId;

    private String candidateName;

    private String candidateEmail;

    private String resumeUrl;

    private String coverLetter;

    private ApplicationStage stage;

    private Integer rating;

    private String notes;

    private LocalDateTime appliedAt;

    private LocalDateTime updatedAt;
}
