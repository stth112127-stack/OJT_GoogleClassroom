package com.spring.repository;

import java.util.List;

import com.spring.entity.ClassInvitation;
import com.spring.entity.ClassInvitation.InvitationRole;

public interface ClassInvitationRepository {

    Integer save(ClassInvitation invitation);

    ClassInvitation findById(Integer invitationId);

    List<ClassInvitation> findByClassroomId(
            Long classroomId);

    List<ClassInvitation> findPendingByUserId(
            Long userId);

    ClassInvitation findExistingInvitation(
            Long classroomId,
            Long userId,
            InvitationRole role);

    void update(ClassInvitation invitation);
}