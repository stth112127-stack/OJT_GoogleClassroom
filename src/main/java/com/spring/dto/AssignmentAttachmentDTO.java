package com.spring.dto;

import java.io.Serializable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AssignmentAttachmentDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long attachmentId;
    private Long assignmentId;
    private String linkUrl;
    private String originalName;
    private String contentType;
    private Long fileSize;

    public boolean isLink() {
        return linkUrl != null && !linkUrl.isBlank();
    }

    public boolean isFile() {
        return originalName != null && !originalName.isBlank();
    }
}
