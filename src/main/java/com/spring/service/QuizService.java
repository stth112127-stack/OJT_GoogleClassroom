package com.spring.service;

import java.util.List;
import java.util.Map;

import com.spring.dto.QuizAttemptDTO;
import com.spring.dto.QuizQuestionForm;

public interface QuizService {

    void addQuestion(Long assignmentId, QuizQuestionForm form, Long teacherId);

    void updateQuestion(Long questionId, QuizQuestionForm form, Long teacherId);

    void deleteQuestion(Long questionId, Long teacherId);

    QuizAttemptDTO myAttempt(Long assignmentId, Long studentId);

    QuizAttemptDTO submitAttempt(Long assignmentId, Long studentId,
                                 Map<Long, String> answers, Map<Long, Long> selectedOptions);

    List<QuizAttemptDTO> listAttempts(Long assignmentId, Long teacherId);

    void returnAttempt(Long attemptId, Long teacherId, Integer score, String feedback);

    void gradeAnswer(Long answerId, Long teacherId, Integer points, String feedback);
}
