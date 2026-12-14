package com.spring.service;

import java.util.List;

import com.spring.dto.ClassInvitationDTO;

public interface ClassInvitationService {

    void inviteStudents(
            Long classroomId,
            Long teacherId,
            List<Long> studentIds);

    List<ClassInvitationDTO> getClassroomInvitations(
            Long classroomId,
            Long teacherId);

    List<ClassInvitationDTO> getPendingInvitations(
            Long userId);

    void acceptInvitation(
            Integer invitationId,
            Long userId);

    void declineInvitation(
            Integer invitationId,
            Long userId);

    void cancelInvitation(
            Integer invitationId,
            Long teacherId);
}