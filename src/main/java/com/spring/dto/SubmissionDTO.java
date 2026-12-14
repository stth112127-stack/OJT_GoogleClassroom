package com.spring.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SubmissionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long submissionId;
    private Long assignmentId;
    private Long studentId;

    private String studentName;
    private String originalName;
    private String textAnswer;
    private String linkUrl;
    private String status;

    private Timestamp submittedAt;
    private Timestamp returnedAt;

    private Integer grade;
    private String feedback;

    private boolean late;
    private boolean canUnsubmit;

    // NEW: Student work display fields
    private String studentEmail;
    private Integer maxPoints;
    private boolean acceptingSubmissions = true;

    public boolean isTurnedIn() {

        return "TURNED_IN".equalsIgnoreCase(status)
                || "RETURNED".equalsIgnoreCase(status);
    }

    public boolean isReturned() {
        return "RETURNED".equalsIgnoreCase(status);
    }

    public boolean isAssigned() {

        return status == null
                || "ASSIGNED".equalsIgnoreCase(status);
    }

    public boolean isMissing() {
        return "MISSING".equalsIgnoreCase(status);
    }

    public boolean isExcused() {
        return "EXCUSED".equalsIgnoreCase(status);
    }

    public boolean isCompleted() {
        return "COMPLETED".equalsIgnoreCase(status);
    }

    public boolean isToReview() {
        return "TURNED_IN".equalsIgnoreCase(status);
    }

    public boolean isGraded() {
        return grade != null;
    }

    public boolean isHasAttachment() {

        return originalName != null
                && !originalName.trim().isEmpty();
    }

    public boolean isHasLink() {

        return linkUrl != null
                && !linkUrl.trim().isEmpty();
    }

    public boolean isHasTextAnswer() {

        return textAnswer != null
                && !textAnswer.trim().isEmpty();
    }

    public String getStatusLabel() {

        if (isReturned()) {
            return "Returned";
        }

        if (isExcused()) {
            return "Excused";
        }

        if (isCompleted()) {
            return "Completed";
        }

        if (isMissing()) {
            return "Missing";
        }

        if (isTurnedIn()) {
            return late ? "Turned in late" : "Turned in";
        }

        if (isAssigned()) {
            return "Assigned";
        }

        return status;
    }
}
