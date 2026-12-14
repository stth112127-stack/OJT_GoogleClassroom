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
public class AssignmentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long assignmentId;
    private Long classroomId;
    private String title;
    private String description;
    private String topic;
    private Long topicId;
    private Timestamp dueDate;
    private Integer maxPoints;
    private Timestamp createdAt;

    private String classworkType = "ASSIGNMENT";
    private String status = "PUBLISHED";

    private Timestamp scheduledAt;
    private Timestamp publishedAt;

    private boolean allowLate = true;
    private boolean allowEditAnswers = true;
    private boolean allowPeerReply;
    private boolean showClassSummary;

    private String teacherName;

    // NEW: Accepting submissions
    private boolean acceptingSubmissions = true;

    private List<AssignmentAttachmentDTO> attachments =
            new ArrayList<>();

    private List<Long> recipientIds =
            new ArrayList<>();

    private List<String> recipientNames =
            new ArrayList<>();

    private List<QuizQuestionDTO> quizQuestions =
            new ArrayList<>();

    private List<QuestionOptionDTO> questionOptions =
            new ArrayList<>();

    private RubricDTO rubric;

    // Existing statistics
    private int assignedCount;
    private int turnedInCount;
    private int gradedCount;
    private int toReviewCount;

    // NEW: Student work statistics
    private int returnedCount;
    private int missingCount;
    private int excusedCount;
    private int completedCount;
    private int pendingCount;

    public boolean isQuiz() {
        return "QUIZ".equalsIgnoreCase(classworkType);
    }

    public boolean isQuestion() {
        return "QUESTION".equalsIgnoreCase(classworkType);
    }

    public boolean isAssignment() {
        return !isQuiz() && !isQuestion();
    }

    public boolean isDraft() {
        return "DRAFT".equalsIgnoreCase(status);
    }

    public boolean isScheduled() {
        return "SCHEDULED".equalsIgnoreCase(status);
    }

    public boolean isPublished() {
        return "PUBLISHED".equalsIgnoreCase(status);
    }

    public boolean isGraded() {
        return maxPoints != null;
    }
}