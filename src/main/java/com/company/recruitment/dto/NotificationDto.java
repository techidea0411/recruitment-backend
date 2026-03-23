package com.company.recruitment.dto;

import com.company.recruitment.enums.NotificationType;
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
public class NotificationDto {

    private UUID id;

    private String title;

    private String message;

    private NotificationType type;

    private boolean readStatus;

    private String link;

    private LocalDateTime createdAt;
}
