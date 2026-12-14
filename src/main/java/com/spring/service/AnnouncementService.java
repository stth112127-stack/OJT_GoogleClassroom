package com.spring.service;

import java.util.List;

import com.spring.dto.AnnouncementCommentDTO;
import com.spring.dto.AnnouncementDTO;

public interface AnnouncementService {

    default void createAnnouncement(
            Long classroomId,
            Long authorId,
            String content) {

        createAnnouncement(
                classroomId,
                authorId,
                content,
                null);
    }

    default void createAnnouncement(
            Long classroomId,
            Long authorId,
            String content,
            String linkUrl) {

        createAnnouncement(
                classroomId,
                authorId,
                content,
                linkUrl,
                true,
                List.of());
    }

    void createAnnouncement(
            Long classroomId,
            Long authorId,
            String content,
            String linkUrl,
            boolean allStudents,
            List<Long> studentIds);

    List<AnnouncementDTO> listAnnouncements(
            Long classroomId,
            Long requesterId);

    void deleteAnnouncement(
            Long announcementId,
            Long requesterId);

    void addComment(
            Long announcementId,
            Long authorId,
            String content);

    List<AnnouncementCommentDTO> listComments(
            Long announcementId,
            Long requesterId);

    void deleteComment(
            Long commentId,
            Long requesterId);
}