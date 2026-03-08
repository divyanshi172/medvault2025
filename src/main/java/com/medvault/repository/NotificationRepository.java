package com.medvault.repository; // Use your actual package name

import com.medvault.model.Notification;
import com.medvault.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Find all notifications for a specific user, ordered by the creation date (newest first)
    List<Notification> findAllByUserOrderByCreatedAtDesc(User user);

    // Find all unread notifications for a user (useful for marking all as read)
    List<Notification> findByUserAndIsRead(User user, boolean isRead);
}