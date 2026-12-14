package com.spring.repository;

import com.spring.entity.Rubric;

public interface RubricRepository {
    void save(Rubric rubric);
    Rubric findByAssignmentId(Long assignmentId);
    Rubric findById(Long id);
    void delete(Rubric rubric);
}
