package com.company.recruitment.service;

import com.company.recruitment.dto.InterviewDto;
import com.company.recruitment.dto.InterviewFeedbackRequest;
import com.company.recruitment.dto.InterviewRequest;
import com.company.recruitment.dto.PageResponse;

import java.util.List;
import java.util.UUID;

public interface InterviewService {

    InterviewDto scheduleInterview(InterviewRequest request);

    InterviewDto getInterviewById(UUID interviewId);

    List<InterviewDto> getInterviewsByApplication(UUID applicationId);

    PageResponse<InterviewDto> getRecruiterInterviews(UUID recruiterId, int page, int size);

    InterviewDto updateInterview(UUID interviewId, InterviewRequest request);

    InterviewDto addFeedback(UUID interviewId, InterviewFeedbackRequest request);

    void cancelInterview(UUID interviewId);
}
