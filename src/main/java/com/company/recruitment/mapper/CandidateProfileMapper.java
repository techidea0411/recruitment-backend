package com.company.recruitment.mapper;

import com.company.recruitment.dto.CandidateProfileDto;
import com.company.recruitment.entity.CandidateProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {EducationMapper.class, ExperienceMapper.class})
public interface CandidateProfileMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    CandidateProfileDto toDto(CandidateProfile candidateProfile);
}
