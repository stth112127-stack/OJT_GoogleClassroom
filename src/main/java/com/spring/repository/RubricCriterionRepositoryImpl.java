package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.RubricCriterion;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class RubricCriterionRepositoryImpl implements RubricCriterionRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(RubricCriterion criterion) {
        sessionFactory.getCurrentSession().saveOrUpdate(criterion);
    }

    @Override
    public RubricCriterion findById(Long id) {
        return sessionFactory.getCurrentSession().get(RubricCriterion.class, id);
    }

    @Override
    public List<RubricCriterion> findByRubricId(Long rubricId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM RubricCriterion c WHERE c.rubric.rubricId = :rid ORDER BY c.position ASC, c.criterionId ASC",
                        RubricCriterion.class)
                .setParameter("rid", rubricId)
                .getResultList();
    }

    @Override
    public void delete(RubricCriterion criterion) {
        sessionFactory.getCurrentSession().delete(criterion);
    }

    @Override
    public void deleteByRubricId(Long rubricId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM RubricCriterion c WHERE c.rubric.rubricId = :rid")
                .setParameter("rid", rubricId)
                .executeUpdate();
    }
}
