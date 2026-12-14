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
public class AnnouncementDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long announcementId;
    private Long classroomId;
    private String authorName;
    private Long authorId;

    private String content;
    private String contentHtml;
    private String linkUrl;

    private boolean allStudents = true;

    private List<Long> studentIds = new ArrayList<>();

    private Timestamp createdAt;
}