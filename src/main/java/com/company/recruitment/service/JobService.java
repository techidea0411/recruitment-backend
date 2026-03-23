package com.company.recruitment.service;

import com.company.recruitment.dto.JobDto;
import com.company.recruitment.dto.JobRequest;
import com.company.recruitment.dto.PageResponse;

import java.util.UUID;

public interface JobService {

    JobDto createJob(UUID recruiterId, JobRequest request);

    JobDto updateJob(UUID jobId, JobRequest request);

    JobDto getJobById(UUID jobId);

    PageResponse<JobDto> getAllJobs(int page, int size, String sortBy, String direction);

    PageResponse<JobDto> getPublishedJobs(int page, int size, String search);

    PageResponse<JobDto> getRecruiterJobs(UUID recruiterId, int page, int size);

    void publishJob(UUID jobId);

    void unpublishJob(UUID jobId);

    void closeJob(UUID jobId);

    void deleteJob(UUID jobId);
}
