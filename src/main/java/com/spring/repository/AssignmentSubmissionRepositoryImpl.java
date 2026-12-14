package com.spring.repository;

import java.util.Collection;
import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.AssignmentSubmission;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AssignmentSubmissionRepositoryImpl implements AssignmentSubmissionRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(AssignmentSubmission s) {
        sessionFactory.getCurrentSession().saveOrUpdate(s);
    }

    @Override
    public AssignmentSubmission findByAssignmentAndStudent(Long assignmentId, Long studentId) {
        var list = sessionFactory.getCurrentSession()
                .createQuery("FROM AssignmentSubmission s WHERE s.assignment.assignmentId = :aid AND s.student.userId = :sid", AssignmentSubmission.class)
                .setParameter("aid", assignmentId)
                .setParameter("sid", studentId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<AssignmentSubmission> findByAssignmentId(Long assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT s FROM AssignmentSubmission s JOIN FETCH s.student WHERE s.assignment.assignmentId = :aid ORDER BY s.submittedAt DESC", AssignmentSubmission.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public List<AssignmentSubmission> findByAssignmentIds(Collection<Long> assignmentIds) {
        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return List.of();
        }
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT s FROM AssignmentSubmission s JOIN FETCH s.student "
                        + "WHERE s.assignment.assignmentId IN (:ids) "
                        + "ORDER BY s.assignment.assignmentId ASC", AssignmentSubmission.class)
                .setParameter("ids", assignmentIds)
                .getResultList();
    }

    @Override
    public List<AssignmentSubmission> findByStudentId(Long studentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT s FROM AssignmentSubmission s JOIN FETCH s.assignment a "
                        + "WHERE s.student.userId = :sid ORDER BY a.dueDate ASC", AssignmentSubmission.class)
                .setParameter("sid", studentId)
                .getResultList();
    }

    @Override
    public AssignmentSubmission findById(Long id) {
        return sessionFactory.getCurrentSession().get(AssignmentSubmission.class, id);
    }

    @Override
    public void delete(AssignmentSubmission submission) {
        sessionFactory.getCurrentSession().delete(submission);
    }

    @Override
    public void deleteByAssignmentId(Long assignmentId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM AssignmentSubmission s WHERE s.assignment.assignmentId = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();
    }
}
