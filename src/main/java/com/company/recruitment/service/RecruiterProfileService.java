package com.company.recruitment.service;

import com.company.recruitment.dto.RecruiterProfileDto;
import com.company.recruitment.dto.RecruiterProfileUpdateRequest;

import java.util.UUID;

public interface RecruiterProfileService {

    RecruiterProfileDto getProfileByUserId(UUID userId);

    RecruiterProfileDto updateProfile(UUID userId, RecruiterProfileUpdateRequest request);
}
