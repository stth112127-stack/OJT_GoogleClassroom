
package com.spring.service;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.AnnouncementCommentDTO;
import com.spring.dto.AnnouncementDTO;

import com.spring.entity.Announcement;
import com.spring.entity.AnnouncementComment;
import com.spring.entity.Classroom;
import com.spring.entity.User;

import com.spring.repository.AnnouncementCommentRepository;
import com.spring.repository.AnnouncementRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AnnouncementServiceImpl
        implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final NotificationService notificationService;
    private final AnnouncementCommentRepository commentRepository;
    private final ClassroomRepository classroomRepository;
    private final UserRepository userRepository;


    // =========================================
    // CHECK TEACHER
    // =========================================

    private boolean isTeacher(
            Classroom classroom,
            Long userId) {

        return classroom != null
                && classroom.getTeacher() != null
                && classroom.getTeacher()
                        .getUserId().equals(userId);
    }


    // =========================================
    // CHECK CLASSROOM ACCESS
    // =========================================

    private void assertCanAccess(
            Long classroomId,
            Long userId) {

        Classroom classroom =
                classroomRepository.findById(classroomId);

        if (classroom == null) {
            throw new IllegalArgumentException(
                    "Classroom not found");
        }

        boolean teacher = isTeacher(classroom, userId);

        boolean member = classroomRepository.isMember(
                classroomId, userId);

        if (!teacher && !member) {

            throw new SecurityException(
                    "Not allowed");
        }
    }


    // =========================================
    // CHECK ANNOUNCEMENT ACCESS
    // =========================================

    private void assertAnnouncementAccess(
            Announcement announcement,
            Long userId) {

        Classroom classroom =
                announcement.getClassroom();

        assertCanAccess(
                classroom.getClassroomId(),
                userId);

        if (isTeacher(classroom, userId)) {
            return;
        }

        if (announcement.isAllStudents()) {
            return;
        }

        boolean selected =
                announcement.getRecipients()
                        .stream()
                        .anyMatch(student ->
                                student.getUserId()
                                       .equals(userId));

        if (!selected) {

            throw new SecurityException(
                    "Announcement is not assigned to you");
        }
    }


    // =========================================
    // HTML SANITIZATION
    // =========================================

    private String sanitizeContent(String content) {

        if (content == null || content.length() > 20000) {

            throw new IllegalArgumentException(
                    "Invalid content");
        }

        Safelist allowedTags = Safelist.none()
                .addTags(
                        "b", "strong",
                        "i", "em",
                        "u",
                        "ul", "ol", "li",
                        "p", "div", "br"
                );

        String cleanHtml = Jsoup.clean(
                content,
                allowedTags);

        String plainText = Jsoup.parse(cleanHtml)
                .text()
                .trim();

        if (plainText.isEmpty()
                || plainText.length() > 5000) {

            throw new IllegalArgumentException(
                    "Invalid announcement content");
        }

        return cleanHtml;
    }


    // =========================================
    // VALIDATE LINK
    // =========================================

    private String validateLink(String linkUrl) {

        if (linkUrl == null
                || linkUrl.trim().isEmpty()) {

            return null;
        }

        String value = linkUrl.trim();

        if (value.length() > 2048) {

            throw new IllegalArgumentException(
                    "Link is too long");
        }

        URI uri = URI.create(value);

        String scheme = uri.getScheme();

        if (scheme == null
                || (!scheme.equalsIgnoreCase("http")
                && !scheme.equalsIgnoreCase("https"))
                || uri.getHost() == null) {

            throw new IllegalArgumentException(
                    "Invalid link URL");
        }

        return value;
    }


    // =========================================
    // CREATE ANNOUNCEMENT
    // =========================================

    @Override
    public void createAnnouncement(
            Long classroomId,
            Long authorId,
            String content,
            String linkUrl,
            boolean allStudents,
            List<Long> studentIds) {

        Classroom classroom =
                classroomRepository.findById(classroomId);

        if (classroom == null) {

            throw new IllegalArgumentException(
                    "Classroom not found");
        }

        if (!isTeacher(classroom, authorId)) {

            throw new SecurityException(
                    "Only teacher can post announcements");
        }

        User author =
                userRepository.findById(authorId);

        if (author == null) {

            throw new IllegalArgumentException(
                    "User not found");
        }

        Announcement announcement =
                new Announcement();

        announcement.setClassroom(classroom);
        announcement.setTeacher(classroom.getTeacher());
        announcement.setAuthor(author);
        announcement.setTitle("Announcement");

        announcement.setContent(
                sanitizeContent(content));

        announcement.setLinkUrl(
                validateLink(linkUrl));

        announcement.setAllStudents(allStudents);


        // Selected students only

        if (!allStudents) {

            if (studentIds == null
                    || studentIds.isEmpty()) {

                throw new IllegalArgumentException(
                        "Select at least one student");
            }

            Set<User> recipients = new HashSet<>();

            for (Long studentId :
                    new HashSet<>(studentIds)) {

                if (studentId == null
                        || !classroomRepository.isMember(
                                classroomId, studentId)) {

                    throw new SecurityException(
                            "Student is not a classroom member");
                }

                User student =
                        userRepository.findById(studentId);

                if (student == null) {

                    throw new IllegalArgumentException(
                            "Student not found");
                }

                recipients.add(student);
            }

            announcement.setRecipients(recipients);
        }

        announcementRepository.save(announcement);
        String link = "/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream";
        String key = "announcement:" + announcement.getAnnouncementId();
        String message = author.getFullName() + " posted a new announcement.";
        if (allStudents) {
            notificationService.notifyClassroomMembers(classroomId, authorId, "ANNOUNCEMENT", "New announcement", message, link, key);
        } else {
            for (Long uid : new HashSet<>(studentIds)) {
                notificationService.notifyUser(uid, classroomId, "ANNOUNCEMENT", "New announcement", message, link, key);
            }
        }
    }


    // =========================================
    // LIST ANNOUNCEMENTS
    // =========================================

    @Override
    @Transactional(readOnly = true)
    public List<AnnouncementDTO> listAnnouncements(
            Long classroomId,
            Long requesterId) {

        assertCanAccess(classroomId, requesterId);

        return announcementRepository
                .findVisibleAnnouncements(
                        classroomId, requesterId)
                .stream()
                .map(a -> {

                    AnnouncementDTO dto =
                            new AnnouncementDTO();

                    dto.setAnnouncementId(
                            a.getAnnouncementId());

                    dto.setClassroomId(classroomId);

                    String safeHtml = Jsoup.clean(
                            a.getContent(),
                            Safelist.none().addTags(
                                    "b", "strong",
                                    "i", "em", "u",
                                    "ul", "ol", "li",
                                    "p", "div", "br"));

                    dto.setContentHtml(safeHtml);

                    dto.setContent(
                            Jsoup.parse(safeHtml).text());

                    try {
                        dto.setLinkUrl(
                                validateLink(a.getLinkUrl()));
                    } catch (IllegalArgumentException e) {
                        dto.setLinkUrl(null);
                    }

                    dto.setCreatedAt(a.getCreatedAt());

                    dto.setAllStudents(
                            a.isAllStudents());

                    if (isTeacher(
                            a.getClassroom(), requesterId)) {

                        dto.setStudentIds(
                                a.getRecipients()
                                .stream()
                                .map(User::getUserId)
                                .collect(Collectors.toList()));
                    }

                    if (a.getAuthor() != null) {

                        dto.setAuthorId(
                                a.getAuthor().getUserId());

                        dto.setAuthorName(
                                a.getAuthor().getFullName());
                    }

                    return dto;

                }).collect(Collectors.toList());
    }


    // =========================================
    // DELETE ANNOUNCEMENT
    // =========================================

    @Override
    public void deleteAnnouncement(
            Long announcementId,
            Long requesterId) {

        Announcement announcement =
                announcementRepository.findById(
                        announcementId);

        if (announcement == null) {
            return;
        }

        if (!isTeacher(
                announcement.getClassroom(),
                requesterId)) {

            throw new SecurityException(
                    "Only teacher can delete");
        }

        for (AnnouncementComment comment :
                commentRepository.findByAnnouncementId(
                        announcementId)) {

            commentRepository.delete(comment);
        }

        announcement.getRecipients().clear();

        announcementRepository.delete(announcement);
    }


    // =========================================
    // ADD COMMENT
    // =========================================

    @Override
    public void addComment(
            Long announcementId,
            Long authorId,
            String content) {

        if (content == null
                || content.trim().isEmpty()
                || content.length() > 2000) {

            throw new IllegalArgumentException(
                    "Invalid comment");
        }

        Announcement announcement =
                announcementRepository.findById(
                        announcementId);

        if (announcement == null) {

            throw new IllegalArgumentException(
                    "Announcement not found");
        }

        assertAnnouncementAccess(
                announcement, authorId);

        User author =
                userRepository.findById(authorId);

        if (author == null) {

            throw new IllegalArgumentException(
                    "User not found");
        }

        AnnouncementComment comment =
                new AnnouncementComment();

        comment.setAnnouncement(announcement);
        comment.setAuthor(author);
        comment.setContent(content.trim());

        commentRepository.save(comment);
    }


    // =========================================
    // LIST COMMENTS
    // =========================================

    @Override
    @Transactional(readOnly = true)
    public List<AnnouncementCommentDTO> listComments(
            Long announcementId,
            Long requesterId) {

        Announcement announcement =
                announcementRepository.findById(
                        announcementId);

        if (announcement == null) {
            return List.of();
        }

        assertAnnouncementAccess(
                announcement, requesterId);

        return commentRepository
                .findByAnnouncementId(announcementId)
                .stream()
                .map(comment -> {

                    AnnouncementCommentDTO dto =
                            new AnnouncementCommentDTO();

                    dto.setCommentId(
                            comment.getCommentId());

                    dto.setAnnouncementId(
                            announcementId);

                    dto.setContent(
                            comment.getContent());

                    dto.setCreatedAt(
                            comment.getCreatedAt());

                    if (comment.getAuthor() != null) {

                        dto.setAuthorId(
                                comment.getAuthor()
                                       .getUserId());

                        dto.setAuthorName(
                                comment.getAuthor()
                                       .getFullName());
                    }

                    return dto;

                }).collect(Collectors.toList());
    }


    // =========================================
    // DELETE COMMENT
    // =========================================

    @Override
    public void deleteComment(
            Long commentId,
            Long requesterId) {

        AnnouncementComment comment =
                commentRepository.findById(commentId);

        if (comment == null) {
            return;
        }

        Announcement announcement =
                comment.getAnnouncement();

        assertAnnouncementAccess(
                announcement, requesterId);

        boolean owner =
                comment.getAuthor() != null
                && comment.getAuthor()
                          .getUserId()
                          .equals(requesterId);

        boolean teacher = isTeacher(
                announcement.getClassroom(),
                requesterId);

        if (!owner && !teacher) {

            throw new SecurityException(
                    "Not allowed");
        }

        commentRepository.delete(comment);
    }
}




