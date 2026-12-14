package com.spring.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AnnouncementCommentDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long commentId;
    private Long announcementId;
    private Long authorId;
    private String authorName;
    private String content;
    private Timestamp createdAt;
}
