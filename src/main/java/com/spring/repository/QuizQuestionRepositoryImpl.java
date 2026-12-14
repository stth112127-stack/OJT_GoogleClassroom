package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.QuizQuestion;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuizQuestionRepositoryImpl implements QuizQuestionRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(QuizQuestion question) {
        sessionFactory.getCurrentSession().saveOrUpdate(question);
    }

    @Override
    public QuizQuestion findById(Long id) {
        return sessionFactory.getCurrentSession().get(QuizQuestion.class, id);
    }

    @Override
    public List<QuizQuestion> findByAssignmentId(Long assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM QuizQuestion q WHERE q.assignment.assignmentId = :aid ORDER BY q.position ASC, q.questionId ASC",
                        QuizQuestion.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public void delete(QuizQuestion question) {
        sessionFactory.getCurrentSession().delete(question);
    }

    @Override
    public void deleteByAssignmentId(Long assignmentId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM QuizQuestion q WHERE q.assignment.assignmentId = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();
    }

    @Override
    public int countByAssignmentId(Long assignmentId) {
        Long count = sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(q) FROM QuizQuestion q WHERE q.assignment.assignmentId = :aid", Long.class)
                .setParameter("aid", assignmentId)
                .uniqueResult();
        return count == null ? 0 : count.intValue();
    }
}
