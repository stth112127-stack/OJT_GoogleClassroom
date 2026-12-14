package com.spring.repository;

import java.util.List;

import com.spring.entity.ClassworkComment;

public interface ClassworkCommentRepository {

    void save(ClassworkComment comment);

    ClassworkComment findById(Long id);

    List<ClassworkComment> findByAssignmentId(
            Long assignmentId);

    List<ClassworkComment> findVisibleByAssignmentId(
            Long assignmentId,
            Long viewerId,
            boolean teacher);

    void delete(ClassworkComment comment);

    void deleteByAssignmentId(Long assignmentId);

    // NEW: Public class comments
    List<ClassworkComment> findPublicComments(
            Long assignmentId);

    // NEW: Private conversation for a specific student
    List<ClassworkComment> findPrivateComments(
            Long assignmentId,
            Long studentId);
}