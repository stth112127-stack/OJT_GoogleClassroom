package com.spring.service;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.Locale;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.entity.Classroom;
import com.spring.entity.User;
import com.spring.repository.ClassroomRepository;

@Service
@Transactional(readOnly = true)
public class InvitationUserSearchService {

    @Autowired
    private SessionFactory sessionFactory;

    @Autowired
    private ClassroomRepository classroomRepository;

    public List<Map<String, Object>> searchUsers(
            Long classroomId,
            Long teacherId,
            String keyword) {

        Classroom classroom =
                classroomRepository.findById(classroomId);

        if (classroom == null) {
            throw new IllegalArgumentException(
                    "Classroom not found.");
        }

        if (!teacherId.equals(
                classroom.getTeacher().getUserId())) {

            throw new SecurityException(
                    "Only the teacher can invite students.");
        }

        List<Map<String, Object>> result =
                new ArrayList<>();

        if (keyword == null
                || keyword.trim().isEmpty()) {

            return result;
        }

        String hql =
                "FROM User u "
                + "WHERE u.userId <> :teacherId "
                + "AND (LOWER(u.fullName) LIKE :keyword "
                + "OR LOWER(u.email) LIKE :keyword) "
                + "ORDER BY u.fullName";

        List<User> users = sessionFactory
                .getCurrentSession()
                .createQuery(hql, User.class)
                .setParameter("teacherId", teacherId)
                .setParameter(
                        "keyword",
                        "%" + keyword.trim()
                        .toLowerCase(Locale.ROOT) + "%")
                .setMaxResults(50)
                .getResultList();

        for (User user : users) {

            if (classroomRepository.isMember(
                    classroomId, user.getUserId())) {

                continue;
            }

            Long pendingCount = sessionFactory
                    .getCurrentSession()
                    .createQuery(
                        "SELECT COUNT(i) "
                        + "FROM ClassInvitation i "
                        + "WHERE i.classroom.classroomId = :cid "
                        + "AND i.invitedUser.userId = :uid "
                        + "AND i.status = :status "
                        + "AND i.invitationRole = :role",
                        Long.class)
                    .setParameter("cid", classroomId)
                    .setParameter("uid", user.getUserId())
                    .setParameter("status",
                        com.spring.entity.ClassInvitation
                        .InvitationStatus.PENDING)
                    .setParameter("role",
                        com.spring.entity.ClassInvitation
                        .InvitationRole.STUDENT)
                    .uniqueResult();

            if (pendingCount != null
                    && pendingCount > 0) {

                continue;
            }

            Map<String, Object> item =
                    new LinkedHashMap<>();

            item.put("userId", user.getUserId());
            item.put("fullName", user.getFullName());
            item.put("email", user.getEmail());

            result.add(item);

            if (result.size() >= 10) {
                break;
            }
        }

        return result;
    }
}