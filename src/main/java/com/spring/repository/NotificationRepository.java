package com.spring.repository;

import java.util.List;

import com.spring.entity.Notification;

public interface NotificationRepository {
    void save(Notification notification);
    Notification findById(Long id);
    List<Notification> findByUserId(Long userId, int limit);
    long countUnread(Long userId);
    boolean existsByUserAndDedupeKey(Long userId, String dedupeKey);
    int markRead(Long notificationId, Long userId);
    int markAllRead(Long userId);
}
