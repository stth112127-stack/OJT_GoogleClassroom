package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.QuizAttempt;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QuizAttemptRepositoryImpl implements QuizAttemptRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(QuizAttempt attempt) {
        sessionFactory.getCurrentSession().saveOrUpdate(attempt);
    }

    @Override
    public QuizAttempt findById(Long id) {
        return sessionFactory.getCurrentSession().get(QuizAttempt.class, id);
    }

    @Override
    public QuizAttempt findByAssignmentAndStudent(Long assignmentId, Long studentId) {
        var list = sessionFactory.getCurrentSession()
                .createQuery("FROM QuizAttempt a WHERE a.assignment.assignmentId = :aid AND a.student.userId = :sid",
                        QuizAttempt.class)
                .setParameter("aid", assignmentId)
                .setParameter("sid", studentId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<QuizAttempt> findByAssignmentId(Long assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT a FROM QuizAttempt a JOIN FETCH a.student s "
                        + "WHERE a.assignment.assignmentId = :aid ORDER BY a.submittedAt DESC",
                        QuizAttempt.class)
                .setParameter("aid", assignmentId)
                .getResultList();
    }

    @Override
    public void deleteByAssignmentId(Long assignmentId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM QuizAttempt a WHERE a.assignment.assignmentId = :aid")
                .setParameter("aid", assignmentId)
                .executeUpdate();
    }
}
