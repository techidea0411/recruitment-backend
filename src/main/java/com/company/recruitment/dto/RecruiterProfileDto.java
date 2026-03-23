package com.company.recruitment.dto;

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
public class RecruiterProfileDto {

    private UUID id;

    private UUID userId;

    private String firstName;

    private String lastName;

    private String email;

    private String department;

    private String designation;

    private String bio;

    private LocalDateTime createdAt;
}
