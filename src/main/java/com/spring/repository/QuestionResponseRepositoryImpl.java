package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.QuestionResponse;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuestionResponseRepositoryImpl implements QuestionResponseRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(QuestionResponse response) {
        sessionFactory.getCurrentSession().saveOrUpdate(response);
    }

    @Override
    public QuestionResponse findById(Long id) {
        return sessionFactory.getCurrentSession().get(QuestionResponse.class, id);
    }

    @Override
    public QuestionResponse findByAssignmentAndStudent(Long assignmentId, Long studentId) {
        var list = sessionFactory.getCurrentSession()
                .createQuery("FROM QuestionResponse r WHERE r.assignment.assignmentId = :aid AND r.student.userId = :sid",
                        QuestionResponse.class)
                .setParameter("aid", assignmentId)
                .setParameter("sid", studentId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<QuestionResponse> findByAssignmentId(Long assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT r FROM QuestionResponse r JOIN FETCH r.student s "
                        + "WHERE r.assignment.assignmentId = :aid ORDER BY r.createdAt ASC",
                        QuestionResponse.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public void deleteByAssignmentId(Long assignmentId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM QuestionResponse r WHERE r.assignment.assignmentId = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();
    }
}
