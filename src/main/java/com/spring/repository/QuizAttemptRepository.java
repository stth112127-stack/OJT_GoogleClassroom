package com.spring.repository;

import java.util.List;

import com.spring.entity.QuizAttempt;

public interface QuizAttemptRepository {
    void save(QuizAttempt attempt);
    QuizAttempt findById(Long id);
    QuizAttempt findByAssignmentAndStudent(Long assignmentId, Long studentId);
    List<QuizAttempt> findByAssignmentId(Long assignmentId);
    void deleteByAssignmentId(Long assignmentId);
}
