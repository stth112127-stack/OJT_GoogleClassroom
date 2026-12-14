package com.spring.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

import org.hibernate.SessionFactory;
import org.hibernate.LockMode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.ClassInvitationDTO;

import com.spring.entity.ClassInvitation;
import com.spring.entity.ClassInvitation.InvitationRole;
import com.spring.entity.ClassInvitation.InvitationStatus;
import com.spring.entity.Classroom;
import com.spring.entity.User;

import com.spring.repository.ClassInvitationRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.UserRepository;

@Service
@Transactional
public class ClassInvitationServiceImpl
        implements ClassInvitationService {

    @Autowired
    private ClassInvitationRepository invitationRepository;

    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionFactory sessionFactory;


    // ==========================================
    // INVITE STUDENTS
    // ==========================================

    @Override
    public void inviteStudents(
            Long classroomId,
            Long teacherId,
            List<Long> studentIds) {

        Classroom classroom = lockClassroom(classroomId);

        validateTeacher(classroom, teacherId);

        validateActiveClassroom(classroom);

        User teacher = userRepository.findById(teacherId);

        if (teacher == null) {
            throw new IllegalArgumentException(
                    "Teacher not found.");
        }

        if (studentIds == null || studentIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select at least one student.");
        }

        for (Long studentId :
                new LinkedHashSet<>(studentIds)) {

            if (studentId == null) {
                continue;
            }

            // Teacher cannot invite themselves
            if (teacherId.equals(studentId)) {
                continue;
            }

            User student =
                    userRepository.findById(studentId);

            if (student == null) {
                throw new IllegalArgumentException(
                        "Selected user not found.");
            }

            // Already joined classroom
            if (classroomRepository.isMember(
                    classroomId, studentId)) {

                continue;
            }

            ClassInvitation existing =
                    invitationRepository
                    .findExistingInvitation(
                            classroomId,
                            studentId,
                            InvitationRole.STUDENT);

            if (existing != null) {

                // Already invited
                if (existing.getStatus()
                        == InvitationStatus.PENDING) {

                    continue;
                }

                // Re-invite previous user
                existing.setStatus(
                        InvitationStatus.PENDING);

                existing.setInvitedBy(teacher);

                existing.setCreatedAt(
                        LocalDateTime.now());

                existing.setRespondedAt(null);

                invitationRepository.update(existing);

            } else {

                ClassInvitation invitation =
                        new ClassInvitation();

                invitation.setClassroom(classroom);

                invitation.setInvitedUser(student);

                invitation.setInvitedBy(teacher);

                invitation.setInvitationRole(
                        InvitationRole.STUDENT);

                invitation.setStatus(
                        InvitationStatus.PENDING);

                invitation.setCreatedAt(
                        LocalDateTime.now());

                invitationRepository.save(invitation);
            }
        }
    }


    // ==========================================
    // GET CLASSROOM INVITATIONS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<ClassInvitationDTO>
            getClassroomInvitations(
                    Long classroomId,
                    Long teacherId) {

        Classroom classroom =
                classroomRepository.findById(classroomId);

        validateTeacher(classroom, teacherId);

        return invitationRepository
                .findByClassroomId(classroomId)
                .stream()
                .filter(invitation ->
                        invitation.getStatus()
                        == InvitationStatus.PENDING)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }


    // ==========================================
    // GET STUDENT PENDING INVITATIONS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<ClassInvitationDTO>
            getPendingInvitations(Long userId) {

        return invitationRepository
                .findPendingByUserId(userId)
                .stream()
                .filter(invitation ->
                        !invitation.getClassroom()
                        .isArchived())
                .map(this::toDTO)
                .collect(Collectors.toList());
    }


    // ==========================================
    // ACCEPT INVITATION
    // ==========================================

    @Override
    public void acceptInvitation(
            Integer invitationId,
            Long userId) {

        ClassInvitation invitation =
                getLockedInvitation(invitationId);

        validateRecipient(invitation, userId);

        validatePending(invitation);

        Classroom classroom =
                invitation.getClassroom();

        validateActiveClassroom(classroom);

        User student = invitation.getInvitedUser();

        if (invitation.getInvitationRole()
                != InvitationRole.STUDENT) {

            throw new IllegalStateException(
                    "Teacher invitation is not supported yet.");
        }

        if (classroom.getTeacher()
                .getUserId().equals(userId)) {

            throw new IllegalStateException(
                    "Classroom owner cannot join as a student.");
        }

        boolean alreadyMember =
                classroomRepository.isMember(
                        classroom.getClassroomId(),
                        student.getUserId());

        if (!alreadyMember) {

            classroomRepository.addStudentToClass(
                    classroom,
                    student);
        }

        invitation.setStatus(
                InvitationStatus.ACCEPTED);

        invitation.setRespondedAt(
                LocalDateTime.now());

        invitationRepository.update(invitation);
    }


    // ==========================================
    // DECLINE INVITATION
    // ==========================================

    @Override
    public void declineInvitation(
            Integer invitationId,
            Long userId) {

        ClassInvitation invitation =
                getLockedInvitation(invitationId);

        validateRecipient(invitation, userId);

        validatePending(invitation);

        invitation.setStatus(
                InvitationStatus.DECLINED);

        invitation.setRespondedAt(
                LocalDateTime.now());

        invitationRepository.update(invitation);
    }


    // ==========================================
    // CANCEL INVITATION
    // ==========================================

    @Override
    public void cancelInvitation(
            Integer invitationId,
            Long teacherId) {

        ClassInvitation invitation =
                getLockedInvitation(invitationId);

        validateTeacher(
                invitation.getClassroom(),
                teacherId);

        validatePending(invitation);

        invitation.setStatus(
                InvitationStatus.CANCELLED);

        invitation.setRespondedAt(
                LocalDateTime.now());

        invitationRepository.update(invitation);
    }


    // ==========================================
    // LOCK CLASSROOM
    // ==========================================

    private Classroom lockClassroom(Long classroomId) {

        Classroom classroom =
                sessionFactory.getCurrentSession()
                .get(
                    Classroom.class,
                    classroomId,
                    LockMode.PESSIMISTIC_WRITE);

        if (classroom == null) {
            throw new IllegalArgumentException(
                    "Classroom not found.");
        }

        return classroom;
    }


    // ==========================================
    // FIND AND LOCK INVITATION
    // ==========================================

    private ClassInvitation getLockedInvitation(
            Integer invitationId) {

        ClassInvitation invitation =
                invitationRepository.findById(invitationId);

        if (invitation == null) {

            throw new IllegalArgumentException(
                    "Invitation not found.");
        }

        lockClassroom(
                invitation.getClassroom()
                .getClassroomId());

        sessionFactory.getCurrentSession()
                .refresh(
                    invitation,
                    LockMode.PESSIMISTIC_WRITE);

        return invitation;
    }


    // ==========================================
    // TEACHER PERMISSION
    // ==========================================

    private void validateTeacher(
            Classroom classroom,
            Long teacherId) {

        if (classroom == null) {

            throw new IllegalArgumentException(
                    "Classroom not found.");
        }

        if (teacherId == null
                || classroom.getTeacher() == null
                || !teacherId.equals(
                        classroom.getTeacher()
                        .getUserId())) {

            throw new SecurityException(
                    "Only the classroom teacher can perform this action.");
        }
    }


    // ==========================================
    // ARCHIVED CLASSROOM VALIDATION
    // ==========================================

    private void validateActiveClassroom(
            Classroom classroom) {

        if (classroom.isArchived()) {

            throw new IllegalStateException(
                    "This classroom is archived.");
        }
    }


    // ==========================================
    // RECIPIENT PERMISSION
    // ==========================================

    private void validateRecipient(
            ClassInvitation invitation,
            Long userId) {

        if (userId == null
                || !userId.equals(
                        invitation.getInvitedUser()
                        .getUserId())) {

            throw new SecurityException(
                    "This invitation does not belong to you.");
        }
    }


    // ==========================================
    // PENDING STATUS VALIDATION
    // ==========================================

    private void validatePending(
            ClassInvitation invitation) {

        if (invitation.getStatus()
                != InvitationStatus.PENDING) {

            throw new IllegalStateException(
                    "This invitation is no longer pending.");
        }
    }


    // ==========================================
    // ENTITY TO DTO
    // ==========================================

    private ClassInvitationDTO toDTO(
            ClassInvitation invitation) {

        ClassInvitationDTO dto =
                new ClassInvitationDTO();

        dto.setInvitationId(
                invitation.getInvitationId());

        dto.setClassroomId(
                invitation.getClassroom()
                .getClassroomId());

        dto.setClassName(
                invitation.getClassroom()
                .getClassName());

        dto.setInvitedUserId(
                invitation.getInvitedUser()
                .getUserId());

        dto.setInvitedUserName(
                invitation.getInvitedUser()
                .getFullName());

        dto.setInvitedUserEmail(
                invitation.getInvitedUser()
                .getEmail());

        dto.setInvitedById(
                invitation.getInvitedBy()
                .getUserId());

        dto.setInvitedByName(
                invitation.getInvitedBy()
                .getFullName());

        dto.setInvitationRole(
                invitation.getInvitationRole()
                .name());

        dto.setStatus(
                invitation.getStatus()
                .name());

        dto.setCreatedAt(
                invitation.getCreatedAt());

        dto.setRespondedAt(
                invitation.getRespondedAt());

        return dto;
    }
}