package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.Announcement;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AnnouncementRepositoryImpl
        implements AnnouncementRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(Announcement a) {

        sessionFactory.getCurrentSession()
                .saveOrUpdate(a);
    }

    @Override
    public List<Announcement> findByClassroomId(
            Long classroomId) {

        return sessionFactory.getCurrentSession()
                .createQuery(
                    "SELECT a FROM Announcement a " +
                    "JOIN FETCH a.author " +
                    "WHERE a.classroom.classroomId = :cid " +
                    "ORDER BY a.createdAt DESC, " +
                    "a.announcementId DESC",
                    Announcement.class)
                .setParameter("cid", classroomId)
                .getResultList();
    }

    @Override
    public List<Announcement> findVisibleAnnouncements(
            Long classroomId,
            Long userId) {

        String hql =
                "SELECT DISTINCT a FROM Announcement a " +
                "JOIN FETCH a.author " +
                "LEFT JOIN a.recipients r " +
                "WHERE a.classroom.classroomId = :cid " +
                "AND (a.allStudents = true " +
                "OR a.classroom.teacher.userId = :uid " +
                "OR r.userId = :uid) " +
                "ORDER BY a.createdAt DESC, " +
                "a.announcementId DESC";

        return sessionFactory.getCurrentSession()
                .createQuery(hql, Announcement.class)
                .setParameter("cid", classroomId)
                .setParameter("uid", userId)
                .getResultList();
    }

    @Override
    public Announcement findById(Long id) {

        return sessionFactory.getCurrentSession()
                .get(Announcement.class, id);
    }

    @Override
    public void delete(Announcement a) {

        sessionFactory.getCurrentSession()
                .delete(a);
    }
}