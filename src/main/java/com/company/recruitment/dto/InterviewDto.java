package com.company.recruitment.dto;

import com.company.recruitment.enums.InterviewStatus;
import com.company.recruitment.enums.InterviewType;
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
public class InterviewDto {

    private UUID id;

    private UUID applicationId;

    private String jobTitle;

    private String candidateName;

    private LocalDateTime scheduledAt;

    private Integer duration;

    private InterviewType interviewType;

    private String meetingLink;

    private String location;

    private String interviewerName;

    private String interviewerEmail;

    private String feedback;

    private Integer interviewRating;

    private InterviewStatus status;

    private LocalDateTime createdAt;
}
