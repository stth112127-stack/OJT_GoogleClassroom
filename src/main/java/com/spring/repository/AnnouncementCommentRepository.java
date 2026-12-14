package com.spring.repository;

import java.util.List;

import com.spring.entity.AnnouncementComment;

public interface AnnouncementCommentRepository {
    void save(AnnouncementComment c);
    List<AnnouncementComment> findByAnnouncementId(Long announcementId);
    AnnouncementComment findById(Long id);
    void delete(AnnouncementComment c);
}
