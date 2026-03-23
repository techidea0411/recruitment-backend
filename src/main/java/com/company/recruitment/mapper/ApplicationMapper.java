package com.company.recruitment.mapper;

import com.company.recruitment.dto.ApplicationDto;
import com.company.recruitment.entity.Application;
import com.company.recruitment.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {

    @Mapping(target = "jobId", source = "job.id")
    @Mapping(target = "jobTitle", source = "job.title")
    @Mapping(target = "candidateId", source = "candidate.id")
    @Mapping(target = "candidateName", source = "candidate", qualifiedByName = "candidateFullName")
    @Mapping(target = "candidateEmail", source = "candidate.email")
    @Mapping(target = "resumeUrl", source = "resumePath")
    @Mapping(target = "notes", source = "recruiterNotes")
    @Mapping(target = "appliedAt", source = "createdAt")
    ApplicationDto toDto(Application application);

    @Named("candidateFullName")
    default String candidateFullName(User candidate) {
        if (candidate == null) {
            return null;
        }
        return candidate.getFirstName() + " " + candidate.getLastName();
    }
}
