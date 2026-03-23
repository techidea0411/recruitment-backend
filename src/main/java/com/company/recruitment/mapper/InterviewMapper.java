package com.company.recruitment.mapper;

import com.company.recruitment.dto.InterviewDto;
import com.company.recruitment.entity.Application;
import com.company.recruitment.entity.Interview;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface InterviewMapper {

    @Mapping(target = "applicationId", source = "application.id")
    @Mapping(target = "jobTitle", source = "application.job.title")
    @Mapping(target = "candidateName", source = "application", qualifiedByName = "applicationCandidateName")
    InterviewDto toDto(Interview interview);

    @Named("applicationCandidateName")
    default String applicationCandidateName(Application application) {
        if (application == null || application.getCandidate() == null) {
            return null;
        }
        return application.getCandidate().getFirstName() + " " + application.getCandidate().getLastName();
    }
}
