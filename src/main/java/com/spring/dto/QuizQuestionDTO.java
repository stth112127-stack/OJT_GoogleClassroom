package com.spring.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuizQuestionDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long questionId;
    private Long assignmentId;
    private String questionText;
    private String questionType;
    private Integer points;
    private Integer position;
    private String correctAnswer;
    private List<QuizOptionDTO> options = new ArrayList<>();

    public boolean isMultipleChoice() {
        return "MULTIPLE_CHOICE".equalsIgnoreCase(questionType);
    }

    public boolean isTrueFalse() {
        return "TRUE_FALSE".equalsIgnoreCase(questionType);
    }

    public boolean isShortAnswer() {
        return "SHORT_ANSWER".equalsIgnoreCase(questionType);
    }
}
