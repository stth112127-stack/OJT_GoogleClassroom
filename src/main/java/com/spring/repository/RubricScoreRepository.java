package com.spring.repository;

import java.util.List;

import com.spring.entity.RubricScore;

public interface RubricScoreRepository {
    void save(RubricScore score);
    RubricScore findByCriterionAndStudent(Long criterionId, Long studentId);
    List<RubricScore> findByRubricAndStudent(Long rubricId, Long studentId);
    void deleteByRubricId(Long rubricId);
    void deleteByRubricAndStudent(Long rubricId, Long studentId);
}
