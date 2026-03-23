package com.company.recruitment.mapper;

import com.company.recruitment.dto.EducationDto;
import com.company.recruitment.dto.EducationRequest;
import com.company.recruitment.entity.Education;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EducationMapper {

    EducationDto toDto(Education education);

    @Mapping(target = "candidateProfile", ignore = true)
    Education toEntity(EducationRequest educationRequest);
}
