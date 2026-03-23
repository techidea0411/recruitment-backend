package com.company.recruitment.mapper;

import com.company.recruitment.dto.ExperienceDto;
import com.company.recruitment.dto.ExperienceRequest;
import com.company.recruitment.entity.Experience;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExperienceMapper {

    ExperienceDto toDto(Experience experience);

    @Mapping(target = "candidateProfile", ignore = true)
    Experience toEntity(ExperienceRequest experienceRequest);
}
