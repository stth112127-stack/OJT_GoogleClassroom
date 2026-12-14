package com.spring.repository;

import java.sql.Timestamp;
import java.util.List;

import org.hibernate.LockMode;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.Assignment;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AssignmentRepositoryImpl
        implements AssignmentRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(Assignment a) {

        sessionFactory.getCurrentSession()
                .saveOrUpdate(a);
    }

    @Override
    public Assignment findById(Long id) {

        return sessionFactory.getCurrentSession()
                .get(Assignment.class, id);
    }

    @Override
    public List<Assignment> findByClassroomId(
            Long classroomId) {

        return sessionFactory.getCurrentSession()
                .createQuery(
                    "FROM Assignment a "
                    + "WHERE a.classroom.classroomId = :cid "
                    + "ORDER BY a.createdAt DESC, "
                    + "a.assignmentId DESC",
                    Assignment.class
                )
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public List<Assignment> findScheduledReady(
            Timestamp now) {

        return sessionFactory.getCurrentSession()
                .createQuery(
                    "FROM Assignment a "
                    + "WHERE a.status = 'SCHEDULED' "
                    + "AND a.scheduledAt IS NOT NULL "
                    + "AND a.scheduledAt <= :now",
                    Assignment.class
                )
                .setParameter("now", now)
                .getResultList();
    }

    @Override
    public void delete(Assignment a) {

        sessionFactory.getCurrentSession()
                .delete(a);
    }

    // NEW
    @Override
    public Assignment findByIdForUpdate(Long id) {

        return sessionFactory.getCurrentSession()
                .get(
                    Assignment.class,
                    id,
                    LockMode.PESSIMISTIC_WRITE
                );
    }
}