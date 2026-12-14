package com.spring.service;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.spring.dto.AssignmentDTO;
import com.spring.dto.ClassworkForm;

public interface AssignmentService {

    Long createClasswork(
            ClassworkForm form,
            Long teacherId,
            List<MultipartFile> files);

    Long createAssignment(
            Long classroomId,
            Long teacherId,
            String title,
            String description,
            String topic,
            Timestamp dueDate,
            Integer maxPoints);

    void updateClasswork(
            Long assignmentId,
            ClassworkForm form,
            Long teacherId);

    AssignmentDTO getDetail(
            Long assignmentId,
            Long requesterId);

    List<AssignmentDTO> listByClassroom(
            Long classroomId,
            Long requesterId);

    List<AssignmentDTO> listUpcomingForClassroom(
            Long classroomId,
            Long requesterId,
            int limit);

    List<AssignmentDTO> listUpcomingForStudent(
            Long studentId,
            int limit);

    void publishScheduled();

    void publishNow(
            Long assignmentId,
            Long teacherId);

    void deleteAssignment(
            Long assignmentId,
            Long teacherId);

    void addAttachment(
            Long assignmentId,
            Long teacherId,
            MultipartFile file,
            String linkUrl);

    void removeAttachment(
            Long attachmentId,
            Long teacherId);

    AttachmentDownload resolveAttachment(
            Long attachmentId,
            Long requesterId);

    void saveRubric(
            Long assignmentId,
            String title,
            String criteriaText,
            Long teacherId);

    Long reuseClasswork(
            Long sourceAssignmentId,
            Long targetClassroomId,
            Long teacherId,
            String status);

    void setAcceptingSubmissions(
            Long assignmentId,
            Long teacherId,
            boolean enabled);

    record AttachmentDownload(
            Long classroomId,
            String originalName,
            String storedName) {
    }
}