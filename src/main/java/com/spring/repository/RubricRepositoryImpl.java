package com.spring.repository;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.Rubric;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class RubricRepositoryImpl implements RubricRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(Rubric rubric) {
        sessionFactory.getCurrentSession().saveOrUpdate(rubric);
    }

    @Override
    public Rubric findByAssignmentId(Long assignmentId) {
        var list = sessionFactory.getCurrentSession()
                .createQuery("FROM Rubric r WHERE r.assignment.assignmentId = :aid", Rubric.class)
                .setParameter("aid", assignmentId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public Rubric findById(Long id) {
        return sessionFactory.getCurrentSession().get(Rubric.class, id);
    }

    @Override
    public void delete(Rubric rubric) {
        sessionFactory.getCurrentSession().delete(rubric);
    }
}
