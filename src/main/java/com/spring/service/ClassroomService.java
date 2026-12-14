package com.spring.service;

import java.util.List;

import com.spring.dto.ClassroomDTO;
import com.spring.dto.UserDTO;

public interface ClassroomService {

    void saveClassroom(ClassroomDTO classroomDTO, Long teacherId);

    List<ClassroomDTO> getClassesForUser(Long userId);

    ClassroomDTO findValidInvite(String classCode);

    boolean joinClassByCode(String classCode, Long studentId);

    ClassroomDTO getClassroomById(Long classroomId);

    List<UserDTO> getClassroomStudents(
            Long classroomId, Long requesterUserId);

    void updateClassroom(
            ClassroomDTO classroomDTO, Long teacherId);

    String resetClassCode(Long classroomId, Long teacherId);

    void setClassCodeEnabled(
            Long classroomId, Long teacherId, boolean enabled);

    void removeStudentsFromClassroom(
            Long classroomId, Long teacherId, List<Long> studentIds);

    void unenrollFromClassroom(
            Long classroomId, Long studentId);

    void archiveClassroom(Long classroomId, Long teacherId);

    void unarchiveClassroom(Long classroomId, Long teacherId);

    List<ClassroomDTO> getArchivedClassesForUser(Long userId);
}




