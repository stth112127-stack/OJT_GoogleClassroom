
package com.spring.repository;

import java.sql.Timestamp;
import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.Notification;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class NotificationRepositoryImpl implements NotificationRepository {

    private final SessionFactory sessionFactory;

    // Expire notifications from the UI after exactly seven days.
    private Timestamp cutoff() {
        return new Timestamp(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000);
    }

    @Override
    public void save(Notification notification) {
        sessionFactory.getCurrentSession().saveOrUpdate(notification);
    }

    @Override
    public Notification findById(Long id) {
        return sessionFactory.getCurrentSession().get(Notification.class, id);
    }

    @Override
    public List<Notification> findByUserId(Long userId, int limit) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Notification n WHERE n.user.userId = :uid AND n.createdAt > :cutoff "
                        + "ORDER BY n.createdAt DESC, n.notificationId DESC", Notification.class)
                .setParameter("uid", userId)
                .setParameter("cutoff", cutoff())
                .setMaxResults(limit <= 0 ? 50 : limit)
                .getResultList();
    }

    @Override
    public long countUnread(Long userId) {
        Long count = sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(n) FROM Notification n WHERE n.user.userId = :uid AND n.readAt IS NULL AND n.createdAt > :cutoff",
                        Long.class)
                .setParameter("uid", userId)
                .setParameter("cutoff", cutoff())
                .uniqueResult();
        return count == null ? 0L : count;
    }

    @Override
    public boolean existsByUserAndDedupeKey(Long userId, String dedupeKey) {
        if (dedupeKey == null) {
            return false;
        }
        Long count = sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(n) FROM Notification n "
                        + "WHERE n.user.userId = :uid AND n.dedupeKey = :key", Long.class)
                .setParameter("uid", userId)
                .setParameter("key", dedupeKey)
                .uniqueResult();
        return count != null && count > 0;
    }

    @Override
    public int markRead(Long notificationId, Long userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("UPDATE Notification n SET n.readAt = :now "
                        + "WHERE n.notificationId = :id AND n.user.userId = :uid AND n.readAt IS NULL")
                .setParameter("now", new Timestamp(System.currentTimeMillis()))
                .setParameter("id", notificationId)
                .setParameter("uid", userId)
                .executeUpdate();
    }

    @Override
    public int markAllRead(Long userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("UPDATE Notification n SET n.readAt = :now "
                        + "WHERE n.user.userId = :uid AND n.readAt IS NULL")
                .setParameter("now", new Timestamp(System.currentTimeMillis()))
                .setParameter("uid", userId)
                .executeUpdate();
    }
}




