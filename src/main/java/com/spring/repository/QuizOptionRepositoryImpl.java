package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.QuizOption;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuizOptionRepositoryImpl implements QuizOptionRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(QuizOption option) {
        sessionFactory.getCurrentSession().saveOrUpdate(option);
    }

    @Override
    public QuizOption findById(Long id) {
        return sessionFactory.getCurrentSession().get(QuizOption.class, id);
    }

    @Override
    public List<QuizOption> findByQuestionId(Long questionId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM QuizOption o WHERE o.question.questionId = :qid ORDER BY o.position ASC, o.optionId ASC",
                        QuizOption.class)
                .setParameter("qid", questionId)
                .getResultList();
    }

    @Override
    public void deleteByQuestionId(Long questionId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM QuizOption o WHERE o.question.questionId = :qid")
                .setParameter("qid", questionId)
                .executeUpdate();
    }
}
