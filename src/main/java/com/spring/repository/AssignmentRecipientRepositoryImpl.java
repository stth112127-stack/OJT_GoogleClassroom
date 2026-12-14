package com.spring.repository;

import java.util.Collection;
import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.AssignmentRecipient;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AssignmentRecipientRepositoryImpl implements AssignmentRecipientRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(AssignmentRecipient recipient) {
        sessionFactory.getCurrentSession().saveOrUpdate(recipient);
    }

    @Override
    public List<AssignmentRecipient> findByAssignmentId(Long assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT r FROM AssignmentRecipient r JOIN FETCH r.student s "
                        + "WHERE r.assignment.assignmentId = :aid ORDER BY s.fullName ASC",
                        AssignmentRecipient.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public List<AssignmentRecipient> findByAssignmentIds(Collection<Long> assignmentIds) {
        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return List.of();
        }
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT r FROM AssignmentRecipient r JOIN FETCH r.student s "
                        + "WHERE r.assignment.assignmentId IN (:ids) ORDER BY s.fullName ASC",
                        AssignmentRecipient.class)
                .setParameter("ids", assignmentIds)
                .getResultList();
    }

    @Override
    public List<Long> findStudentIdsByAssignmentId(Long assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT r.student.userId FROM AssignmentRecipient r "
                        + "WHERE r.assignment.assignmentId = :aid", Long.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public boolean exists(Long assignmentId, Long studentId) {
        Long count = sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(r) FROM AssignmentRecipient r "
                        + "WHERE r.assignment.assignmentId = :aid AND r.student.userId = :sid", Long.class)
                .setParameter("aid", assignmentId)
                .setParameter("sid", studentId)
                .uniqueResult();
        return count != null && count > 0;
    }

    @Override
    public void deleteByAssignmentId(Long assignmentId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM AssignmentRecipient r WHERE r.assignment.assignmentId = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();
    }
}
