package com.spring.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.spring.entity.Topic;

@Repository
public class TopicRepositoryImpl implements TopicRepository {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    // Create Topic
    @Override
    public Long save(Topic topic) {

        getSession().persist(topic);

        return topic.getTopicId();
    }

    // Find Topic By ID
    @Override
    public Topic findById(Long topicId) {

        return getSession().get(Topic.class, topicId);
    }

    // Get All Topics By Classroom ID
    @Override
    public List<Topic> findByClassroomId(Long classroomId) {

        String hql = "FROM Topic t "
                   + "WHERE t.classroom.classroomId = :classroomId "
                   + "ORDER BY t.createdAt DESC, t.topicId DESC";

        return getSession()
                .createQuery(hql, Topic.class)
                .setParameter("classroomId", classroomId)
                .getResultList();
    }

    // Check Duplicate Topic Name
    @Override
    public boolean existsByName(
            Long classroomId,
            String topicName) {

        String hql = "SELECT COUNT(t) FROM Topic t "
                   + "WHERE t.classroom.classroomId = :classroomId "
                   + "AND LOWER(t.topicName) = LOWER(:topicName)";

        Long count = getSession()
                .createQuery(hql, Long.class)
                .setParameter("classroomId", classroomId)
                .setParameter("topicName", topicName)
                .uniqueResult();

        return count != null && count > 0;
    }

    // Update Topic
    @Override
    public void update(Topic topic) {

        getSession().merge(topic);
    }

    // Delete Topic
    @Override
    public void delete(Topic topic) {

        getSession().remove(topic);
    }
}