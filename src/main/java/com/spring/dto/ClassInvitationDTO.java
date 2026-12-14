package com.spring.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ClassInvitationDTO {

    private Integer invitationId;

    private Long classroomId;
    private String className;

    private Long invitedUserId;
    private String invitedUserName;
    private String invitedUserEmail;

    private Long invitedById;
    private String invitedByName;

    private String invitationRole;
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;
}