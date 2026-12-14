package com.spring.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ClassworkCommentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long commentId;
    private Long assignmentId;

    private Long authorId;
    private String authorName;

    // NEW: Private conversation student
    private Long studentId;
    private String studentName;

    private String content;
    private boolean privateComment;
    private Timestamp createdAt;

    public boolean isPublicComment() {
        return !privateComment;
    }
}