package com.company.recruitment.service;

import com.company.recruitment.dto.NotificationDto;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.enums.NotificationType;

import java.util.UUID;

public interface NotificationService {

    void sendNotification(UUID recipientId, String title, String message, NotificationType type, String link);

    PageResponse<NotificationDto> getUserNotifications(UUID userId, int page, int size);

    long getUnreadCount(UUID userId);

    void markAsRead(UUID notificationId);

    void markAllAsRead(UUID userId);
}
