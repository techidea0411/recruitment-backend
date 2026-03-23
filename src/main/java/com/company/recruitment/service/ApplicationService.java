package com.company.recruitment.service;

import com.company.recruitment.dto.ApplicationDto;
import com.company.recruitment.dto.ApplicationRequest;
import com.company.recruitment.dto.ApplicationStageUpdateRequest;
import com.company.recruitment.dto.PageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface ApplicationService {

    ApplicationDto apply(UUID candidateId, ApplicationRequest request, MultipartFile resume);

    ApplicationDto getApplicationById(UUID applicationId);

    PageResponse<ApplicationDto> getApplicationsByJob(UUID jobId, int page, int size);

    PageResponse<ApplicationDto> getApplicationsByCandidate(UUID candidateId, int page, int size);

    ApplicationDto updateStage(UUID applicationId, ApplicationStageUpdateRequest request);

    ApplicationDto rateCandidate(UUID applicationId, Integer rating);

    void withdrawApplication(UUID applicationId, UUID candidateId);
}
