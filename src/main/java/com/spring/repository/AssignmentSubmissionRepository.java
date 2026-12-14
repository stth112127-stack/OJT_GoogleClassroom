package com.spring.repository;

import java.util.Collection;
import java.util.List;

import com.spring.entity.AssignmentSubmission;

public interface AssignmentSubmissionRepository {
    void save(AssignmentSubmission s);
    AssignmentSubmission findByAssignmentAndStudent(Long assignmentId, Long studentId);
    List<AssignmentSubmission> findByAssignmentId(Long assignmentId);
    List<AssignmentSubmission> findByAssignmentIds(Collection<Long> assignmentIds);
    List<AssignmentSubmission> findByStudentId(Long studentId);
    AssignmentSubmission findById(Long id);
    void delete(AssignmentSubmission submission);
    void deleteByAssignmentId(Long assignmentId);
}
