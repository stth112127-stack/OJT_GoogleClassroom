package com.spring.service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.ClassworkCommentDTO;
import com.spring.entity.Assignment;
import com.spring.entity.Classroom;
import com.spring.entity.ClassworkComment;
import com.spring.entity.User;

import com.spring.repository.AssignmentRecipientRepository;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.ClassworkCommentRepository;
import com.spring.repository.UserRepository;

import com.spring.util.HtmlUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ClassworkCommentServiceImpl
        implements ClassworkCommentService {

    private final ClassworkCommentRepository commentRepository;
    private final NotificationService notificationService;
    private final AssignmentRepository assignmentRepository;
    private final ClassroomRepository classroomRepository;
    private final AssignmentRecipientRepository recipientRepository;
    private final UserRepository userRepository;


    // ==========================================
    // CHECK TEACHER
    // ==========================================

    private boolean teacherOf(Classroom c, Long userId) {

        return userId != null
                && c != null
                && c.getTeacher() != null
                && Objects.equals(
                        c.getTeacher().getUserId(),
                        userId);
    }


    // ==========================================
    // CHECK ASSIGNED STUDENT
    // ==========================================

    private boolean isAssignedStudent(
            Assignment assignment,
            Long studentId) {

        if (studentId == null) {
            return false;
        }

        Classroom classroom = assignment.getClassroom();

        if (teacherOf(classroom, studentId)) {
            return false;
        }

        if (!classroomRepository.isMember(
                classroom.getClassroomId(),
                studentId)) {

            return false;
        }

        List<Long> recipients =
                recipientRepository.findStudentIdsByAssignmentId(
                        assignment.getAssignmentId());

        return recipients.isEmpty()
                || recipients.contains(studentId);
    }


    // ==========================================
    // CHECK CLASSWORK ACCESS
    // ==========================================

    private Assignment assertCanAccess(
            Long assignmentId,
            Long userId) {

        if (userId == null) {
            throw new SecurityException("Login required");
        }

        Assignment assignment =
                assignmentRepository.findById(assignmentId);

        if (assignment == null) {
            throw new IllegalArgumentException(
                    "Classwork not found");
        }

        Classroom classroom = assignment.getClassroom();

        if (teacherOf(classroom, userId)) {
            return assignment;
        }

        if (!assignment.isPublished()) {
            throw new SecurityException(
                    "Classwork is not available");
        }

        if (!isAssignedStudent(assignment, userId)) {
            throw new SecurityException(
                    "Not assigned to you");
        }

        return assignment;
    }


    // ==========================================
    // EXISTING ADD COMMENT METHOD
    // ==========================================

    @Override
    public void addComment(
            Long assignmentId,
            Long authorId,
            String content,
            boolean privateComment) {

        addComment(
                assignmentId,
                authorId,
                content,
                privateComment,
                null);
    }


    // ==========================================
    // ADD PUBLIC / PRIVATE COMMENT
    // ==========================================

    @Override
    public void addComment(
            Long assignmentId,
            Long authorId,
            String content,
            boolean privateComment,
            Long studentId) {

        if (content == null
                || content.trim().isEmpty()
                || content.trim().length() > 2000) {

            throw new IllegalArgumentException(
                    "Comment is required and must not exceed 2000 characters");
        }

        Assignment assignment =
                assertCanAccess(assignmentId, authorId);

        User author = userRepository.findById(authorId);

        if (author == null) {
            throw new IllegalArgumentException(
                    "User not found");
        }

        boolean teacher = teacherOf(
                assignment.getClassroom(),
                authorId);

        User targetStudent = null;

        if (privateComment) {

            Long targetStudentId;

            if (teacher) {

                if (studentId == null) {
                    throw new IllegalArgumentException(
                            "Please select a student");
                }

                targetStudentId = studentId;

            } else {

                if (studentId != null
                        && !Objects.equals(studentId, authorId)) {

                    throw new SecurityException(
                            "Cannot access another student's conversation");
                }

                targetStudentId = authorId;
            }

            if (!isAssignedStudent(
                    assignment,
                    targetStudentId)) {

                throw new SecurityException(
                        "Student is not assigned to this classwork");
            }

            targetStudent =
                    userRepository.findById(targetStudentId);

            if (targetStudent == null) {
                throw new IllegalArgumentException(
                        "Student not found");
            }
        }

        ClassworkComment comment = new ClassworkComment();

        comment.setAssignment(assignment);
        comment.setAuthor(author);
        comment.setStudent(targetStudent);

        comment.setContent(
                HtmlUtil.escape(content.trim()));

        comment.setPrivateComment(privateComment);

        commentRepository.save(comment);
        if (privateComment && teacher && targetStudent != null) {
            notificationService.notifyUser(targetStudent.getUserId(), assignment.getClassroom().getClassroomId(),
                    "PRIVATE_COMMENT", "Private comment", "Your teacher sent you a private comment.",
                    "/classroom/classwork?id=" + assignmentId, "private-comment:" + comment.getCommentId());
        }
    }


    // ==========================================
    // EXISTING LIST COMMENTS METHOD
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<ClassworkCommentDTO> listComments(
            Long assignmentId,
            Long viewerId,
            boolean teacher) {

        Assignment assignment =
                assertCanAccess(assignmentId, viewerId);

        // Never trust the supplied teacher flag
        boolean teacherView = teacherOf(
                assignment.getClassroom(),
                viewerId);

        return commentRepository
                .findVisibleByAssignmentId(
                        assignmentId,
                        viewerId,
                        teacherView)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }


    // ==========================================
    // PUBLIC CLASS COMMENTS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<ClassworkCommentDTO> listPublicComments(
            Long assignmentId,
            Long viewerId) {

        assertCanAccess(assignmentId, viewerId);

        return commentRepository
                .findPublicComments(assignmentId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }


    // ==========================================
    // PRIVATE STUDENT CONVERSATION
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<ClassworkCommentDTO> listPrivateComments(
            Long assignmentId,
            Long viewerId,
            Long studentId) {

        Assignment assignment =
                assertCanAccess(assignmentId, viewerId);

        boolean teacher = teacherOf(
                assignment.getClassroom(),
                viewerId);

        Long targetStudentId;

        if (teacher) {

            if (studentId == null) {
                throw new IllegalArgumentException(
                        "Please select a student");
            }

            targetStudentId = studentId;

        } else {

            if (studentId != null
                    && !Objects.equals(studentId, viewerId)) {

                throw new SecurityException(
                        "Not allowed");
            }

            targetStudentId = viewerId;
        }

        if (!isAssignedStudent(
                assignment,
                targetStudentId)) {

            throw new SecurityException(
                    "Student is not assigned to this classwork");
        }

        return commentRepository
                .findPrivateComments(
                        assignmentId,
                        targetStudentId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }


    // ==========================================
    // DELETE COMMENT
    // ==========================================

    @Override
    public void deleteComment(
            Long commentId,
            Long requesterId) {

        ClassworkComment comment =
                commentRepository.findById(commentId);

        if (comment == null) {
            return;
        }

        Assignment assignment =
                assertCanAccess(
                        comment.getAssignment().getAssignmentId(),
                        requesterId);

        boolean teacher = teacherOf(
                assignment.getClassroom(),
                requesterId);

        boolean owner =
                comment.getAuthor() != null
                && Objects.equals(
                        comment.getAuthor().getUserId(),
                        requesterId);

        if (!teacher && !owner) {

            throw new SecurityException(
                    "Not allowed to delete this comment");
        }

        if (Boolean.TRUE.equals(comment.getPrivateComment())
                && !teacher) {

            if (comment.getStudent() == null
                    || !Objects.equals(
                            comment.getStudent().getUserId(),
                            requesterId)) {

                throw new SecurityException(
                        "Not allowed");
            }
        }

        commentRepository.delete(comment);
    }


    // ==========================================
    // ENTITY TO DTO
    // ==========================================

    private ClassworkCommentDTO toDTO(
            ClassworkComment comment) {

        ClassworkCommentDTO dto =
                new ClassworkCommentDTO();

        dto.setCommentId(comment.getCommentId());

        if (comment.getAssignment() != null) {

            dto.setAssignmentId(
                    comment.getAssignment().getAssignmentId());
        }

        if (comment.getAuthor() != null) {

            dto.setAuthorId(
                    comment.getAuthor().getUserId());

            dto.setAuthorName(
                    comment.getAuthor().getFullName());
        }

        if (comment.getStudent() != null) {

            dto.setStudentId(
                    comment.getStudent().getUserId());

            dto.setStudentName(
                    comment.getStudent().getFullName());
        }

        dto.setContent(comment.getContent());

        dto.setPrivateComment(
                Boolean.TRUE.equals(
                        comment.getPrivateComment()));

        dto.setCreatedAt(comment.getCreatedAt());

        return dto;
    }
}




