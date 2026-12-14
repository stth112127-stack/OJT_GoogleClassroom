package com.spring.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.ClassroomDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.Classroom;
import com.spring.entity.User;
import com.spring.mapper.ClassroomMapper;
import com.spring.mapper.UserMapper;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomRepository classroomRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final ClassroomMapper classroomMapper;
    private final UserMapper userMapper;

    @Override
    public void saveClassroom(ClassroomDTO classroomDTO, Long teacherId) {
        User teacher = userRepository.findById(teacherId);
        if (teacher == null) {
            throw new IllegalArgumentException("Teacher not found: " + teacherId);
        }

        Classroom classroom = classroomMapper.toEntity(classroomDTO);
        classroom.setClassroomId(null);
        classroom.setClassCode(generateClassCode());
        classroom.setTeacher(teacher);

        classroomRepository.save(classroom);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassroomDTO> getClassesForUser(Long userId) {
        return classroomRepository.findClassesByUserId(userId)
                .stream()
                .filter(c -> !c.isArchived())
                .map(classroomMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ClassroomDTO findValidInvite(String classCode) {
        if (classCode == null || classCode.trim().isEmpty()) return null;
        Classroom c = classroomRepository.findByClassCode(classCode.trim());
        if (c == null || !c.isClassCodeEnabled() || c.isArchived()) return null;
        return classroomMapper.toDto(c);
    }

    @Override
    public boolean joinClassByCode(String classCode, Long studentId) {

        if (classCode == null || classCode.trim().isEmpty()) {
            return false;
        }

        Classroom classroom = classroomRepository
                .findByClassCode(classCode.trim());

        if (classroom == null) {
            return false;
        }

        // Disabled class code cannot be used
        if (!classroom.isClassCodeEnabled()) {
            return false;
        }

        // Archived classrooms cannot accept new members
        if (classroom.isArchived()) {
            return false;
        }

        // Teacher cannot join their own class
        if (classroom.getTeacher() != null
                && classroom.getTeacher().getUserId().equals(studentId)) {
            return false;
        }

        User student = userRepository.findById(studentId);

        if (student == null) {
            return false;
        }

        return classroomRepository.addStudentToClass(
                classroom, student);
    }

    @Override
    @Transactional(readOnly = true)
    public ClassroomDTO getClassroomById(Long classroomId) {
        return classroomMapper.toDto(classroomRepository.findById(classroomId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getClassroomStudents(Long classroomId, Long requesterUserId) {
        Classroom classroom = classroomRepository.findById(classroomId);
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        boolean isTeacher = classroom.getTeacher() != null
                && classroom.getTeacher().getUserId() != null
                && classroom.getTeacher().getUserId().equals(requesterUserId);
        boolean isMember = classroomRepository.isMember(classroomId, requesterUserId);
        if (!isTeacher && !isMember) {
            throw new SecurityException("Not allowed");
        }
        return classroomRepository.findMembersByClassroomId(classroomId)
                .stream()
                .map(cm -> userMapper.toDto(cm.getStudent()))
                .collect(Collectors.toList());
    }

    @Override
    public void updateClassroom(ClassroomDTO classroomDTO, Long teacherId) {
        if (classroomDTO == null || classroomDTO.getClassroomId() == null) {
            throw new IllegalArgumentException("Invalid classroom");
        }
        Classroom classroom = classroomRepository.findById(classroomDTO.getClassroomId());
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        if (classroom.getTeacher() == null
                || classroom.getTeacher().getUserId() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {
            throw new SecurityException("Only the teacher can update this classroom");
        }
        classroom.setClassName(trim(classroomDTO.getClassName()));
        classroom.setSection(trim(classroomDTO.getSection()));
        classroom.setSubject(trim(classroomDTO.getSubject()));
        classroom.setRoom(trim(classroomDTO.getRoom()));
        classroomRepository.save(classroom);
    }
    @Override
    public String resetClassCode(Long classroomId, Long teacherId) {

        Classroom classroom = classroomRepository.findById(classroomId);

        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }

        if (classroom.getTeacher() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {

            throw new SecurityException(
                    "Only teacher can reset class code");
        }

        String newCode = null;

        for (int i = 0; i < 10; i++) {

            String candidate = generateClassCode();

            if (classroomRepository.findByClassCode(candidate) == null) {
                newCode = candidate;
                break;
            }
        }

        if (newCode == null) {
            throw new IllegalStateException("Cannot generate class code");
        }

        classroom.setClassCode(newCode);

        classroomRepository.save(classroom);

        return newCode;
    }

    @Override
    public void removeStudentsFromClassroom(Long classroomId, Long teacherId, List<Long> studentIds) {
        Classroom classroom = classroomRepository.findById(classroomId);
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        if (classroom.getTeacher() == null
                || classroom.getTeacher().getUserId() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {
            throw new SecurityException("Only the teacher can remove students");
        }
        if (studentIds == null || studentIds.isEmpty()) {
            return;
        }
        for (Long sid : studentIds) {
            if (sid == null) {
                continue;
            }
            classroomRepository.removeMember(classroomId, sid);
        }
    }

    @Override
    public void unenrollFromClassroom(Long classroomId, Long studentId) {
        Classroom classroom = classroomRepository.findById(classroomId);
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        if (classroom.getTeacher() != null
                && classroom.getTeacher().getUserId() != null
                && classroom.getTeacher().getUserId().equals(studentId)) {
            throw new SecurityException("Teacher cannot unenroll from own classroom");
        }
        boolean wasMember = classroomRepository.isMember(classroomId, studentId);
        classroomRepository.removeMember(classroomId, studentId);
        if (wasMember && classroom.getTeacher() != null) {
            User student = userRepository.findById(studentId);
            notificationService.notifyUser(classroom.getTeacher().getUserId(), classroomId, "STUDENT_UNENROLLED", "Student unenrolled",
                    (student == null ? "A student" : student.getFullName()) + " left your classroom.",
                    "/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=people", null);
        }
    }

    private String generateClassCode() {
        return "CLS-" + UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    @Override
    public void archiveClassroom(Long classroomId, Long teacherId) {
        Classroom classroom = classroomRepository.findById(classroomId);
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        if (classroom.getTeacher() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {
            throw new SecurityException("Only the teacher can archive this classroom");
        }
        classroom.setArchived(true);
        classroom.setArchivedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        classroom.setClassCodeEnabled(false);
        classroomRepository.save(classroom);
    }

    @Override
    public void unarchiveClassroom(Long classroomId, Long teacherId) {
        Classroom classroom = classroomRepository.findById(classroomId);
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        if (classroom.getTeacher() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {
            throw new SecurityException("Only the teacher can restore this classroom");
        }
        classroom.setArchived(false);
        classroom.setArchivedAt(null);
        classroomRepository.save(classroom);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassroomDTO> getArchivedClassesForUser(Long userId) {
        return classroomRepository.findClassesByUserId(userId).stream()
                .filter(Classroom::isArchived)
                .map(classroomMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void setClassCodeEnabled(
            Long classroomId,
            Long teacherId,
            boolean enabled) {

        Classroom classroom = classroomRepository.findById(classroomId);

        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }

        if (classroom.getTeacher() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {

            throw new SecurityException(
                    "Only teacher can change class code settings");
        }

        classroom.setClassCodeEnabled(enabled);

        classroomRepository.save(classroom);
    }
    
    
}








