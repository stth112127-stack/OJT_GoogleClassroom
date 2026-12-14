package com.spring.dto;

import java.io.Serializable;
import java.sql.Timestamp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NotificationDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long notificationId;
    private Long classroomId;
    private String type;
    private String title;
    private String message;
    private String link;
    private boolean read;
    private Timestamp createdAt;
}
