package com.spring.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.entity.ClassInvitation;
import com.spring.entity.ClassInvitation.InvitationRole;
import com.spring.entity.ClassInvitation.InvitationStatus;

@Repository
public class ClassInvitationRepositoryImpl
        implements ClassInvitationRepository {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    // Create invitation
    @Override
    public Integer save(ClassInvitation invitation) {

        getSession().persist(invitation);

        return invitation.getInvitationId();
    }

    // Find invitation by ID
    @Override
    public ClassInvitation findById(
            Integer invitationId) {

        return getSession().get(
                ClassInvitation.class,
                invitationId);
    }

    // Get all invitations for a classroom
    @Override
    public List<ClassInvitation> findByClassroomId(
            Long classroomId) {

        String hql =
                "SELECT i FROM ClassInvitation i "
                + "JOIN FETCH i.classroom "
                + "JOIN FETCH i.invitedUser "
                + "JOIN FETCH i.invitedBy "
                + "WHERE i.classroom.classroomId = :classroomId "
                + "ORDER BY i.createdAt DESC";

        return getSession()
                .createQuery(hql, ClassInvitation.class)
                .setParameter("classroomId", classroomId)
                .getResultList();
    }

    // Get pending invitations for logged-in user
    @Override
    public List<ClassInvitation> findPendingByUserId(
            Long userId) {

        String hql =
                "SELECT i FROM ClassInvitation i "
                + "JOIN FETCH i.classroom "
                + "JOIN FETCH i.invitedUser "
                + "JOIN FETCH i.invitedBy "
                + "WHERE i.invitedUser.userId = :userId "
                + "AND i.status = :status "
                + "ORDER BY i.createdAt DESC";

        return getSession()
                .createQuery(hql, ClassInvitation.class)
                .setParameter("userId", userId)
                .setParameter(
                        "status",
                        InvitationStatus.PENDING)
                .getResultList();
    }

    // Check existing invitation
    @Override
    public ClassInvitation findExistingInvitation(
            Long classroomId,
            Long userId,
            InvitationRole role) {

        String hql =
                "FROM ClassInvitation i "
                + "WHERE i.classroom.classroomId = :classroomId "
                + "AND i.invitedUser.userId = :userId "
                + "AND i.invitationRole = :role "
                + "ORDER BY i.invitationId DESC";

        return getSession()
                .createQuery(hql, ClassInvitation.class)
                .setParameter("classroomId", classroomId)
                .setParameter("userId", userId)
                .setParameter("role", role)
                .setMaxResults(1)
                .uniqueResult();
    }

    // Update invitation status
    @Override
    public void update(ClassInvitation invitation) {

        getSession().merge(invitation);
    }
}