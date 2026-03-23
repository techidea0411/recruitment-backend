package com.company.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateProfileUpdateRequest {

    private String headline;

    private String summary;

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
}
