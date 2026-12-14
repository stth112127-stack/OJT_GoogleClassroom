package com.spring.dto;

import java.io.Serializable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuizOptionDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long optionId;
    private String optionText;
    private boolean correct;
    private int position;
}
