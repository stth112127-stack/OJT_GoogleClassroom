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
@Table(name = "classwork_comments")
@Getter
@Setter
public class ClassworkComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id")
    private Long commentId;

    @ManyToOne
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    // NEW: Student associated with the private conversation
    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "private_comment")
    private Boolean privateComment = Boolean.FALSE;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Timestamp createdAt;

    public boolean isPrivateComment() {
        return Boolean.TRUE.equals(privateComment);
    }

    public boolean isPublicComment() {
        return !Boolean.TRUE.equals(privateComment);
    }
}