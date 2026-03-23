package com.company.recruitment.mapper;

import com.company.recruitment.dto.NotificationDto;
import com.company.recruitment.entity.Notification;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    NotificationDto toDto(Notification notification);
}
