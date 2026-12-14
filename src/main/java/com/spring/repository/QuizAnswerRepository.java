package com.spring.repository;

import java.util.List;

import com.spring.entity.QuizAnswer;

public interface QuizAnswerRepository {
    void save(QuizAnswer answer);
    QuizAnswer findById(Long id);
    List<QuizAnswer> findByAttemptId(Long attemptId);
    QuizAnswer findByAttemptAndQuestion(Long attemptId, Long questionId);
    void deleteByAttemptId(Long attemptId);
}
