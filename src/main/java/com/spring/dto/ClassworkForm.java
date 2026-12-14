package com.spring.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * Everything the classwork editor posts. A single form handles assignments,
 * quizzes, questions and materials-style reuse because the shared fields
 * (title, instructions, topic, schedule, recipients) are identical.
 */
@Getter
@Setter
@NoArgsConstructor
public class ClassworkForm implements Serializable {
    private static final long serialVersionUID = 1L;

    
    
    private Long classroomId;
    private String classworkType = "ASSIGNMENT";
    private String title;
    private String description;
    private Long topicId;
    private String topicName;
    private String dueDate;

    @Min(value = 0, message = "Points must be between 0 and 100.")
    @Max(value = 100, message = "Points must be between 0 and 100.")
    private Integer maxPoints;

    private String status = "PUBLISHED";
    private String scheduledAt;

    private List<Long> recipientIds = new ArrayList<>();

    private boolean allowLate = true;
    private boolean allowEditAnswers = true;
    private boolean allowPeerReply;
    private boolean showClassSummary;

    private List<String> linkUrls = new ArrayList<>();

    // Question (classwork type QUESTION)
    private String questionText;
    private String questionKind = "SHORT_ANSWER";
    private String questionOptionsText;

    // Rubric
    private String rubricTitle;
    private String rubricCriteriaText;
}
