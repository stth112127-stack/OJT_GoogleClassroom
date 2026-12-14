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
public class QuizQuestionForm implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long questionId;
    private String questionText;
    private String questionType = "MULTIPLE_CHOICE";
    private Integer points = 1;
    private String correctAnswer;
    /** One option per line; prefix the correct option with an asterisk. */
    private String optionsText;
    private List<String> options = new ArrayList<>();
    private int correctIndex = -1;
}
