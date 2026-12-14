package com.spring.repository;

import java.util.List;

import com.spring.entity.QuizQuestion;

public interface QuizQuestionRepository {
    void save(QuizQuestion question);
    QuizQuestion findById(Long id);
    List<QuizQuestion> findByAssignmentId(Long assignmentId);
    void delete(QuizQuestion question);
    void deleteByAssignmentId(Long assignmentId);
    int countByAssignmentId(Long assignmentId);
}
