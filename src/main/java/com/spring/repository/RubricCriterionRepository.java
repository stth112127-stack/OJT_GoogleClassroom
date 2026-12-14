package com.spring.repository;

import java.util.List;

import com.spring.entity.RubricCriterion;

public interface RubricCriterionRepository {
    void save(RubricCriterion criterion);
    RubricCriterion findById(Long id);
    List<RubricCriterion> findByRubricId(Long rubricId);
    void delete(RubricCriterion criterion);
    void deleteByRubricId(Long rubricId);
}
