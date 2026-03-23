package com.company.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateProfileDto {

    private UUID id;

    private UUID userId;

    private String firstName;

    private String lastName;

    private String email;

    private String headline;

    private String summary;

    private String resumePath;

    private String skills;

    private Integer experienceYears;

    private String currentCompany;

    private String currentTitle;

    private String portfolioUrl;

    private String linkedinUrl;

    private String githubUrl;

    private String city;

    private String state;

    private String country;

    private List<EducationDto> educations;

    private List<ExperienceDto> experiences;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
