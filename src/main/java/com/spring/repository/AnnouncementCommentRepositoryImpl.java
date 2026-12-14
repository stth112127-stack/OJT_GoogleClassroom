package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.AnnouncementComment;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AnnouncementCommentRepositoryImpl implements AnnouncementCommentRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(AnnouncementComment c) {
        sessionFactory.getCurrentSession().saveOrUpdate(c);
    }

    @Override
    public List<AnnouncementComment> findByAnnouncementId(Long announcementId) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT c FROM AnnouncementComment c JOIN FETCH c.author WHERE c.announcement.announcementId = :aid ORDER BY c.createdAt ASC, c.commentId ASC", AnnouncementComment.class)
                .setParameter("aid", announcementId)
                .getResultList();
    }

    @Override
    public AnnouncementComment findById(Long id) {
        return sessionFactory.getCurrentSession().get(AnnouncementComment.class, id);
    }

    @Override
    public void delete(AnnouncementComment c) {
        sessionFactory.getCurrentSession().delete(c);
    }
}
