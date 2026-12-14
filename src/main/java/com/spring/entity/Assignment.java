package com.spring.entity;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "assignments")
@Getter
@Setter
public class Assignment {

    public static final String TYPE_ASSIGNMENT = "ASSIGNMENT";
    public static final String TYPE_QUIZ = "QUIZ";
    public static final String TYPE_QUESTION = "QUESTION";

    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_SCHEDULED = "SCHEDULED";
    public static final String STATUS_PUBLISHED = "PUBLISHED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "assignment_id")
    private Long assignmentId;

    @ManyToOne
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "topic", length = 120)
    private String topic;

    @Column(name = "topic_id")
    private Long topicId;

    @Column(name = "due_date")
    private Timestamp dueDate;

    @Column(name = "max_points")
    private Integer maxPoints;

    @Column(name = "classwork_type", length = 20)
    private String classworkType = TYPE_ASSIGNMENT;

    @Column(name = "status", length = 20)
    private String status = STATUS_PUBLISHED;

    @Column(name = "scheduled_at")
    private Timestamp scheduledAt;

    @Column(name = "published_at")
    private Timestamp publishedAt;

    @Column(name = "allow_late")
    private Boolean allowLate = Boolean.TRUE;

    @Column(name = "allow_edit_answers")
    private Boolean allowEditAnswers = Boolean.TRUE;

    @Column(name = "allow_peer_reply")
    private Boolean allowPeerReply = Boolean.FALSE;

    @Column(name = "show_class_summary")
    private Boolean showClassSummary = Boolean.FALSE;

    // NEW: Teacher can enable or disable submissions
    @Column(name = "accepting_submissions", nullable = false)
    private Boolean acceptingSubmissions = Boolean.TRUE;

    @Column(
        name = "created_at",
        insertable = false,
        updatable = false
    )
    private Timestamp createdAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;

    @PrePersist
    public void prePersist() {

        if (classworkType == null) {
            classworkType = TYPE_ASSIGNMENT;
        }

        if (status == null) {
            status = STATUS_PUBLISHED;
        }

        if (acceptingSubmissions == null) {
            acceptingSubmissions = Boolean.TRUE;
        }

        if (updatedAt == null) {
            updatedAt =
                new Timestamp(System.currentTimeMillis());
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt =
            new Timestamp(System.currentTimeMillis());
    }

    public boolean isQuiz() {
        return TYPE_QUIZ.equalsIgnoreCase(classworkType);
    }

    public boolean isQuestion() {
        return TYPE_QUESTION.equalsIgnoreCase(classworkType);
    }

    public boolean isPublished() {
        return STATUS_PUBLISHED.equalsIgnoreCase(status);
    }

    public boolean isGraded() {
        return maxPoints != null;
    }

    public boolean isAcceptingSubmissions() {
        return Boolean.TRUE.equals(acceptingSubmissions);
    }
}