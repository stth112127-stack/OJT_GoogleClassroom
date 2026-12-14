package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.QuestionOption;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuestionOptionRepositoryImpl implements QuestionOptionRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(QuestionOption option) {
        sessionFactory.getCurrentSession().saveOrUpdate(option);
    }

    @Override
    public List<QuestionOption> findByAssignmentId(Long assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM QuestionOption o WHERE o.assignment.assignmentId = :aid ORDER BY o.position ASC, o.optionId ASC",
                        QuestionOption.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public void deleteByAssignmentId(Long assignmentId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM QuestionOption o WHERE o.assignment.assignmentId = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();
    }
}
