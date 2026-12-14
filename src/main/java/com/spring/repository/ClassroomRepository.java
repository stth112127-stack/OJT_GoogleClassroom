package com.spring.repository;

import java.util.List;

import com.spring.entity.ClassMember;
import com.spring.entity.Classroom;
import com.spring.entity.User;

/**
 * Persistence contract for Classroom. Works with entities only.
 */
public interface ClassroomRepository {

    void save(Classroom classroom);

    Classroom findById(Long classroomId);

    Classroom findByClassCode(String classCode);

    List<Classroom> findClassesByUserId(Long userId);

    boolean addStudentToClass(Classroom classroom, User student);

    List<ClassMember> findMembersByClassroomId(Long classroomId);

    boolean isMember(Long classroomId, Long studentId);

    void removeMember(Long classroomId, Long studentId);
}
