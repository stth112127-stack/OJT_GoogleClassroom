package com.spring.dto;

import java.io.Serializable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuizAnswerDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long answerId;
    private Long questionId;
    private Long selectedOptionId;
    private String answerText;
    private Boolean correct;
    private Integer awardedPoints;
    private String feedback;
}
