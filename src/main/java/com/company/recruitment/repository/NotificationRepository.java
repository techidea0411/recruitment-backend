package com.company.recruitment.repository;

import com.company.recruitment.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByRecipientIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    long countByRecipientIdAndReadStatus(UUID userId, boolean readStatus);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.readStatus = true WHERE n.recipient.id = :userId")
    void markAllAsReadByRecipientId(@Param("userId") UUID userId);
}
