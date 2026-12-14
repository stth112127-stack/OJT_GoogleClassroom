package com.spring.service;

import java.util.List;

import com.spring.dto.QuestionResponseDTO;

public interface QuestionService {

    QuestionResponseDTO submitResponse(Long assignmentId, Long studentId, String responseText, Long optionId);

    QuestionResponseDTO myResponse(Long assignmentId, Long studentId);

    List<QuestionResponseDTO> listResponses(Long assignmentId, Long teacherId);

    void gradeResponse(Long responseId, Long teacherId, Integer grade, String feedback);
}
