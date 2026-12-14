package com.spring.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.spring.dto.SubmissionDTO;

public interface SubmissionService {

    SubmissionDTO turnIn(Long assignmentId, Long studentId, MultipartFile file,
                         String textAnswer, String linkUrl);

    void unsubmit(Long assignmentId, Long studentId);

    void gradeSubmission(Long submissionId, Long teacherId, Integer grade, String feedback);

    void returnWork(Long submissionId, Long teacherId, Integer grade, String feedback);

    SubmissionDTO mySubmission(Long assignmentId, Long studentId);

    List<SubmissionDTO> listForAssignment(Long assignmentId, Long teacherId);

    List<SubmissionDTO> listForStudent(Long studentId);

    SubmissionDTO getById(Long submissionId, Long requesterId);

    record SubmissionDownload(String storedName, String originalName, Long classroomId) {
    }

    SubmissionDownload resolveDownload(Long submissionId, Long requesterId);
}
