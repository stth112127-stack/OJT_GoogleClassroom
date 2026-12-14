package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.QuizAnswer;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuizAnswerRepositoryImpl implements QuizAnswerRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(QuizAnswer answer) {
        sessionFactory.getCurrentSession().saveOrUpdate(answer);
    }

    @Override
    public QuizAnswer findById(Long id) {
        return sessionFactory.getCurrentSession().get(QuizAnswer.class, id);
    }

    @Override
    public List<QuizAnswer> findByAttemptId(Long attemptId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM QuizAnswer a WHERE a.attempt.attemptId = :aid ORDER BY a.question.position ASC, a.answerId ASC",
                        QuizAnswer.class)
                .setParameter("aid", attemptId)
                .getResultList();
    }

    @Override
    public QuizAnswer findByAttemptAndQuestion(Long attemptId, Long questionId) {
        var list = sessionFactory.getCurrentSession()
                .createQuery("FROM QuizAnswer a WHERE a.attempt.attemptId = :aid AND a.question.questionId = :qid",
                        QuizAnswer.class)
                .setParameter("aid", attemptId)
                .setParameter("qid", questionId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void deleteByAttemptId(Long attemptId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM QuizAnswer a WHERE a.attempt.attemptId = :aid")
                .setParameter("aid", attemptId)
                .executeUpdate();
    }
}
