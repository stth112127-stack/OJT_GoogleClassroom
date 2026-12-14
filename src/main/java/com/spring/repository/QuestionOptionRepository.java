package com.spring.repository;

import java.util.List;

import com.spring.entity.QuestionOption;

public interface QuestionOptionRepository {
    void save(QuestionOption option);
    List<QuestionOption> findByAssignmentId(Long assignmentId);
    void deleteByAssignmentId(Long assignmentId);
}
