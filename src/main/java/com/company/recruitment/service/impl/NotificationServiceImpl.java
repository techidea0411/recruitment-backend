package com.company.recruitment.service.impl;

import com.company.recruitment.dto.NotificationDto;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.entity.Notification;
import com.company.recruitment.entity.User;
import com.company.recruitment.enums.NotificationType;
import com.company.recruitment.exception.ResourceNotFoundException;
import com.company.recruitment.mapper.NotificationMapper;
import com.company.recruitment.repository.NotificationRepository;
import com.company.recruitment.repository.UserRepository;
import com.company.recruitment.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;

    @Override
    public void sendNotification(UUID recipientId, String title, String message, NotificationType type, String link) {
        log.info("Sending notification to user: {} - title: {}", recipientId, title);

        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + recipientId));

        Notification notification = Notification.builder()
                .recipient(recipient)
                .title(title)
                .message(message)
                .type(type)
                .readStatus(false)
                .link(link)
                .build();

        notificationRepository.save(notification);
        log.info("Notification sent successfully to user: {}", recipientId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationDto> getUserNotifications(UUID userId, int page, int size) {
        log.info("Fetching notifications for user: {} - page: {}, size: {}", userId, page, size);

        Page<Notification> notificationPage = notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));

        List<NotificationDto> content = notificationPage.getContent().stream()
                .map(notificationMapper::toDto)
                .collect(Collectors.toList());

        return toPageResponse(notificationPage, content);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        log.info("Getting unread notification count for user: {}", userId);

        return notificationRepository.countByRecipientIdAndReadStatus(userId, false);
    }

    @Override
    public void markAsRead(UUID notificationId) {
        log.info("Marking notification as read: {}", notificationId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        notification.setReadStatus(true);
        notificationRepository.save(notification);

        log.info("Notification marked as read: {}", notificationId);
    }

    @Override
    public void markAllAsRead(UUID userId) {
        log.info("Marking all notifications as read for user: {}", userId);

        notificationRepository.markAllAsReadByRecipientId(userId);

        log.info("All notifications marked as read for user: {}", userId);
    }

    private <T> PageResponse<T> toPageResponse(Page<?> page, List<T> content) {
        return PageResponse.<T>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
