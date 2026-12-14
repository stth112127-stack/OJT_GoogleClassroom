package com.spring.service;

import java.util.List;

import com.spring.dto.NotificationDTO;

public interface NotificationService {
    void notifyUser(Long userId, Long classroomId, String type, String title,
                    String message, String link, String dedupeKey);

    void notifyClassroomMembers(Long classroomId, Long exceptUserId, String type,
                                String title, String message, String link, String dedupeKey);

    List<NotificationDTO> listForUser(Long userId, int limit);

    long unreadCount(Long userId);

    void markRead(Long notificationId, Long userId);

    void markAllRead(Long userId);
}
