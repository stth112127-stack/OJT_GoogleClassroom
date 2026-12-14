package com.spring.repository;

import java.util.List;

import com.spring.entity.QuizOption;

public interface QuizOptionRepository {
    void save(QuizOption option);
    QuizOption findById(Long id);
    List<QuizOption> findByQuestionId(Long questionId);
    void deleteByQuestionId(Long questionId);
}
