package com.spring.repository;

import java.util.List;

import com.spring.entity.QuestionResponse;

public interface QuestionResponseRepository {
    void save(QuestionResponse response);
    QuestionResponse findById(Long id);
    QuestionResponse findByAssignmentAndStudent(Long assignmentId, Long studentId);
    List<QuestionResponse> findByAssignmentId(Long assignmentId);
    void deleteByAssignmentId(Long assignmentId);
}
