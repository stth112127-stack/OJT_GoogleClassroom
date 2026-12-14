package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.ClassworkComment;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ClassworkCommentRepositoryImpl
        implements ClassworkCommentRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(ClassworkComment comment) {

        sessionFactory.getCurrentSession()
                .saveOrUpdate(comment);
    }

    @Override
    public ClassworkComment findById(Long id) {

        return sessionFactory.getCurrentSession()
                .get(ClassworkComment.class, id);
    }

    @Override
    public List<ClassworkComment> findByAssignmentId(
            Long assignmentId) {

        return sessionFactory.getCurrentSession()
                .createQuery(
                    "SELECT c FROM ClassworkComment c "
                    + "JOIN FETCH c.author a "
                    + "LEFT JOIN FETCH c.student s "
                    + "WHERE c.assignment.assignmentId = :aid "
                    + "ORDER BY c.createdAt ASC, "
                    + "c.commentId ASC",
                    ClassworkComment.class
                )
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public List<ClassworkComment> findVisibleByAssignmentId(
            Long assignmentId,
            Long viewerId,
            boolean teacher) {

        String hql =
                "SELECT c FROM ClassworkComment c "
                + "JOIN FETCH c.author a "
                + "LEFT JOIN FETCH c.student s "
                + "WHERE c.assignment.assignmentId = :aid ";

        if (teacher) {

            hql +=
                "AND (c.privateComment = false "
                + "OR (c.privateComment = true "
                + "AND s.userId IS NOT NULL)) ";

        } else {

            hql +=
                "AND (c.privateComment = false "
                + "OR (c.privateComment = true "
                + "AND s.userId = :viewerId)) ";
        }

        hql +=
                "ORDER BY c.createdAt ASC, "
                + "c.commentId ASC";

        var query = sessionFactory.getCurrentSession()
                .createQuery(hql, ClassworkComment.class)
                .setParameter("aid", assignmentId);

        if (!teacher) {
            query.setParameter("viewerId", viewerId);
        }

        return query.getResultList();
    }

    // NEW: Public class comments
    @Override
    public List<ClassworkComment> findPublicComments(
            Long assignmentId) {

        return sessionFactory.getCurrentSession()
                .createQuery(
                    "SELECT c FROM ClassworkComment c "
                    + "JOIN FETCH c.author a "
                    + "WHERE c.assignment.assignmentId = :aid "
                    + "AND c.privateComment = false "
                    + "ORDER BY c.createdAt ASC, "
                    + "c.commentId ASC",
                    ClassworkComment.class
                )
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    // NEW: Teacher and specific student conversation
    @Override
    public List<ClassworkComment> findPrivateComments(
            Long assignmentId,
            Long studentId) {

        return sessionFactory.getCurrentSession()
                .createQuery(
                    "SELECT c FROM ClassworkComment c "
                    + "JOIN FETCH c.author a "
                    + "JOIN FETCH c.student s "
                    + "WHERE c.assignment.assignmentId = :aid "
                    + "AND c.privateComment = true "
                    + "AND s.userId = :sid "
                    + "ORDER BY c.createdAt ASC, "
                    + "c.commentId ASC",
                    ClassworkComment.class
                )
                .setParameter("aid", assignmentId)
                .setParameter("sid", studentId)
                .getResultList();
    }

    @Override
    public void delete(ClassworkComment comment) {

        sessionFactory.getCurrentSession()
                .delete(comment);
    }

    @Override
    public void deleteByAssignmentId(Long assignmentId) {

        sessionFactory.getCurrentSession()
                .createQuery(
                    "DELETE FROM ClassworkComment c "
                    + "WHERE c.assignment.assignmentId = :aid"
                )
                .setParameter("aid", assignmentId)
                .executeUpdate();
    }
}