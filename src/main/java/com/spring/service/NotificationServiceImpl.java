
package com.spring.service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.NotificationDTO;
import com.spring.entity.ClassMember;
import com.spring.entity.Notification;
import com.spring.entity.User;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.NotificationRepository;
import com.spring.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final ClassroomRepository classroomRepository;

    @Override
    public void notifyUser(Long userId, Long classroomId, String type, String title,
                           String message, String link, String dedupeKey) {
        if (userId == null) {
            return;
        }
        if (dedupeKey != null && notificationRepository.existsByUserAndDedupeKey(userId, dedupeKey)) {
            return;
        }
        User user = userRepository.findById(userId);
        if (user == null || !user.isNotificationEnabled()) {
            return;
        }
        Notification n = new Notification();
        n.setUser(user);
        n.setClassroomId(classroomId);
        n.setType(type == null || type.length() > 40 ? "INFO" : type);
        n.setTitle(title == null ? null : (title.length() > 200 ? title.substring(0, 200) : title));
        n.setMessage(message);
        n.setLink(link);
        n.setDedupeKey(dedupeKey);
        notificationRepository.save(n);
    }

    @Override
    public void notifyClassroomMembers(Long classroomId, Long exceptUserId, String type,
                                       String title, String message, String link, String dedupeKey) {
        List<ClassMember> members = classroomRepository.findMembersByClassroomId(classroomId);
        for (ClassMember member : members) {
            if (member.getStudent() == null) {
                continue;
            }
            Long uid = member.getStudent().getUserId();
            if (exceptUserId != null && Objects.equals(uid, exceptUserId)) {
                continue;
            }
            String key = dedupeKey == null ? null : dedupeKey + ":u" + uid;
            notifyUser(uid, classroomId, type, title, message, link, key);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDTO> listForUser(Long userId, int limit) {
        return notificationRepository.findByUserId(userId, limit).stream().map(n -> {
            NotificationDTO dto = new NotificationDTO();
            dto.setNotificationId(n.getNotificationId());
            dto.setClassroomId(n.getClassroomId());
            dto.setType(n.getType());
            dto.setTitle(n.getTitle());
            dto.setMessage(n.getMessage());
            dto.setLink(n.getLink());
            dto.setRead(n.getReadAt() != null);
            dto.setCreatedAt(n.getCreatedAt());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return notificationRepository.countUnread(userId);
    }

    @Override
    public void markRead(Long notificationId, Long userId) {
        notificationRepository.markRead(notificationId, userId);
    }

    @Override
    public void markAllRead(Long userId) {
        notificationRepository.markAllRead(userId);
    }
}




