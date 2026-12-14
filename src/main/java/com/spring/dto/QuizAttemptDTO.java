package com.spring.dto;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuizAttemptDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long attemptId;
    private Long assignmentId;
    private Long studentId;
    private String studentName;
    private Timestamp startedAt;
    private Timestamp submittedAt;
    private Integer score;
    private String status;
    private boolean returned;
    private List<QuizAnswerDTO> answers = new ArrayList<>();
}
