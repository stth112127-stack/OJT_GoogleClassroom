package com.spring.repository;

import java.util.Collection;
import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.AssignmentAttachment;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AssignmentAttachmentRepositoryImpl implements AssignmentAttachmentRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(AssignmentAttachment attachment) {
        sessionFactory.getCurrentSession().saveOrUpdate(attachment);
    }

    @Override
    public AssignmentAttachment findById(Long id) {
        return sessionFactory.getCurrentSession().get(AssignmentAttachment.class, id);
    }

    @Override
    public List<AssignmentAttachment> findByAssignmentId(Long assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM AssignmentAttachment a WHERE a.assignment.assignmentId = :aid ORDER BY a.attachmentId ASC",
                        AssignmentAttachment.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public List<AssignmentAttachment> findByAssignmentIds(Collection<Long> assignmentIds) {
        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return List.of();
        }
        return sessionFactory.getCurrentSession()
                .createQuery("FROM AssignmentAttachment a WHERE a.assignment.assignmentId IN (:ids) "
                        + "ORDER BY a.attachmentId ASC", AssignmentAttachment.class)
                .setParameter("ids", assignmentIds)
                .getResultList();
    }

    @Override
    public void delete(AssignmentAttachment attachment) {
        sessionFactory.getCurrentSession().delete(attachment);
    }

    @Override
    public void deleteByAssignmentId(Long assignmentId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM AssignmentAttachment a WHERE a.assignment.assignmentId = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();
    }
}
