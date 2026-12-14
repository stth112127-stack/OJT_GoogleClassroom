package com.spring.service;

import java.util.List;

import com.spring.dto.ClassworkCommentDTO;

public interface ClassworkCommentService {

    // Existing method
    void addComment(
            Long assignmentId,
            Long authorId,
            String content,
            boolean privateComment);

    // NEW: Private comment with target student
    void addComment(
            Long assignmentId,
            Long authorId,
            String content,
            boolean privateComment,
            Long studentId);

    // Existing method
    List<ClassworkCommentDTO> listComments(
            Long assignmentId,
            Long viewerId,
            boolean teacher);

    // NEW: Public class comments
    List<ClassworkCommentDTO> listPublicComments(
            Long assignmentId,
            Long viewerId);

    // NEW: Private conversation
    List<ClassworkCommentDTO> listPrivateComments(
            Long assignmentId,
            Long viewerId,
            Long studentId);

    void deleteComment(
            Long commentId,
            Long requesterId);
}