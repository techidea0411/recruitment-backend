package com.company.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperienceDto {

    private UUID id;

    private String company;

    private String title;

    private String location;

    private LocalDate startDate;

    private LocalDate endDate;

    private boolean current;

    private String description;
}
