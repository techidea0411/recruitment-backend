package com.company.recruitment.mapper;

import com.company.recruitment.dto.JobDto;
import com.company.recruitment.dto.JobRequest;
import com.company.recruitment.entity.Application;
import com.company.recruitment.entity.Job;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface JobMapper {

    @Mapping(target = "recruiterName", source = "recruiter", qualifiedByName = "recruiterFullName")
    @Mapping(target = "recruiterId", source = "recruiter.id")
    @Mapping(target = "applicationCount", source = "applications", qualifiedByName = "applicationListSize")
    JobDto toDto(Job job);

    @Mapping(target = "recruiter", ignore = true)
    @Mapping(target = "applications", ignore = true)
    @Mapping(target = "status", ignore = true)
    Job toEntity(JobRequest jobRequest);

    @Named("recruiterFullName")
    default String recruiterFullName(com.company.recruitment.entity.User recruiter) {
        if (recruiter == null) {
            return null;
        }
        return recruiter.getFirstName() + " " + recruiter.getLastName();
    }

    @Named("applicationListSize")
    default int applicationListSize(List<Application> applications) {
        if (applications == null) {
            return 0;
        }
        return applications.size();
    }
}
