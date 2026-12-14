package com.spring.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuestionResponseDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long responseId;
    private Long assignmentId;
    private Long studentId;
    private String studentName;
    private String responseText;
    private Long optionId;
    private Integer grade;
    private String feedback;
    private Timestamp createdAt;
}
