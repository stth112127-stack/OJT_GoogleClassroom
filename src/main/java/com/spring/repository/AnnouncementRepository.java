package com.spring.repository;

import java.util.List;
import com.spring.entity.Announcement;

public interface AnnouncementRepository {

    void save(Announcement a);

    List<Announcement> findByClassroomId(Long classroomId);

    List<Announcement> findVisibleAnnouncements(
            Long classroomId,
            Long userId);

    Announcement findById(Long id);

    void delete(Announcement a);
}