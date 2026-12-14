package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.RubricScore;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class RubricScoreRepositoryImpl implements RubricScoreRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(RubricScore score) {
        sessionFactory.getCurrentSession().saveOrUpdate(score);
    }

    @Override
    public RubricScore findByCriterionAndStudent(Long criterionId, Long studentId) {
        var list = sessionFactory.getCurrentSession()
                .createQuery("FROM RubricScore s WHERE s.criterion.criterionId = :cid AND s.student.userId = :sid",
                        RubricScore.class)
                .setParameter("cid", criterionId)
                .setParameter("sid", studentId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<RubricScore> findByRubricAndStudent(Long rubricId, Long studentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM RubricScore s WHERE s.criterion.rubric.rubricId = :rid AND s.student.userId = :sid",
                        RubricScore.class)
                .setParameter("rid", rubricId)
                .setParameter("sid", studentId)
                .getResultList();
    }

    @Override
    public void deleteByRubricId(Long rubricId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM RubricScore s WHERE s.criterion.rubric.rubricId = :rid")
                .setParameter("rid", rubricId)
                .executeUpdate();
    }

    @Override
    public void deleteByRubricAndStudent(Long rubricId, Long studentId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM RubricScore s "
                        + "WHERE s.criterion.rubric.rubricId = :rid AND s.student.userId = :sid")
                .setParameter("rid", rubricId)
                .setParameter("sid", studentId)
                .executeUpdate();
    }
}
