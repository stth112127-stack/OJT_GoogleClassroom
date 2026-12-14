package com.spring.entity;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "assignment_submissions")
@Getter
@Setter
public class AssignmentSubmission {

    public static final String STATUS_ASSIGNED = "ASSIGNED";

    public static final String STATUS_TURNED_IN = "TURNED_IN";

    public static final String STATUS_RETURNED = "RETURNED";

    public static final String STATUS_MISSING = "MISSING";

    // NEW STATUS
    public static final String STATUS_EXCUSED = "EXCUSED";

    public static final String STATUS_COMPLETED = "COMPLETED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "submission_id")
    private Long submissionId;

    @ManyToOne
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "original_name", length = 255)
    private String originalName;

    @Column(name = "stored_name", length = 255)
    private String storedName;

    @Column(name = "content_type", length = 150)
    private String contentType;

    @Column(name = "text_answer", columnDefinition = "TEXT")
    private String textAnswer;

    @Column(name = "link_url", length = 500)
    private String linkUrl;

    @Column(name = "status", length = 20)
    private String status = STATUS_TURNED_IN;

    @Column(name = "submitted_at")
    private Timestamp submittedAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;

    @Column(name = "returned_at")
    private Timestamp returnedAt;

    @Column(name = "grade")
    private Integer grade;

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    public boolean isTurnedIn() {
        return STATUS_TURNED_IN.equalsIgnoreCase(status)
            || STATUS_RETURNED.equalsIgnoreCase(status);
    }

    public boolean isReturned() {
        return STATUS_RETURNED.equalsIgnoreCase(status);
    }

    public boolean isAssigned() {
        return STATUS_ASSIGNED.equalsIgnoreCase(status);
    }

    public boolean isMissing() {
        return STATUS_MISSING.equalsIgnoreCase(status);
    }

    public boolean isExcused() {
        return STATUS_EXCUSED.equalsIgnoreCase(status);
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equalsIgnoreCase(status);
    }
}