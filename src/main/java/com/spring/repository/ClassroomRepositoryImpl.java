package com.spring.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.ClassMember;
import com.spring.entity.Classroom;
import com.spring.entity.User;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ClassroomRepositoryImpl implements ClassroomRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(Classroom classroom) {
        sessionFactory.getCurrentSession().saveOrUpdate(classroom);
    }

    @Override
    public Classroom findById(Long classroomId) {
        return sessionFactory.getCurrentSession()
                .get(Classroom.class, classroomId);
    }

    @Override
    public Classroom findByClassCode(String classCode) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Classroom WHERE classCode = :code", Classroom.class)
                .setParameter("code", classCode)
                .uniqueResult();
    }

    @Override
    public List<Classroom> findClassesByUserId(Long userId) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "SELECT DISTINCT c FROM Classroom c "
                      + "LEFT JOIN ClassMember cm ON c.classroomId = cm.classroom.classroomId "
                      + "WHERE c.teacher.userId = :userId OR cm.student.userId = :userId",
                        Classroom.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public boolean addStudentToClass(Classroom classroom, User student) {
        Session session = sessionFactory.getCurrentSession();

        Long count = session.createQuery(
                "SELECT COUNT(cm) FROM ClassMember cm "
              + "WHERE cm.classroom.classroomId = :classroomId "
              + "AND cm.student.userId = :studentId",
                Long.class)
                .setParameter("classroomId", classroom.getClassroomId())
                .setParameter("studentId", student.getUserId())
                .uniqueResult();

        if (count != null && count > 0) {
            return false;
        }

        ClassMember member = new ClassMember();
        member.setClassroom(classroom);
        member.setStudent(student);
        session.save(member);

        return true;
    }

    @Override
    public List<ClassMember> findMembersByClassroomId(Long classroomId) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "SELECT cm FROM ClassMember cm "
                      + "JOIN FETCH cm.student s "
                      + "WHERE cm.classroom.classroomId = :classroomId "
                      + "ORDER BY s.fullName ASC",
                        ClassMember.class)
                .setParameter("classroomId", classroomId)
                .getResultList();
    }

    @Override
    public boolean isMember(Long classroomId, Long studentId) {
        Long count = sessionFactory.getCurrentSession()
                .createQuery(
                        "SELECT COUNT(cm) FROM ClassMember cm "
                      + "WHERE cm.classroom.classroomId = :classroomId "
                      + "AND cm.student.userId = :studentId",
                        Long.class)
                .setParameter("classroomId", classroomId)
                .setParameter("studentId", studentId)
                .uniqueResult();
        return count != null && count > 0;
    }

    @Override
    public void removeMember(Long classroomId, Long studentId) {
        Session session = sessionFactory.getCurrentSession();
        session.createQuery(
                "DELETE FROM ClassMember cm "
              + "WHERE cm.classroom.classroomId = :classroomId "
              + "AND cm.student.userId = :studentId")
                .setParameter("classroomId", classroomId)
                .setParameter("studentId", studentId)
                .executeUpdate();
    }
}
