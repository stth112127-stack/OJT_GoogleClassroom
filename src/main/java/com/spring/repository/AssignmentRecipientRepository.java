package com.spring.repository;

import java.util.Collection;
import java.util.List;

import com.spring.entity.AssignmentRecipient;

public interface AssignmentRecipientRepository {
    void save(AssignmentRecipient recipient);
    List<AssignmentRecipient> findByAssignmentId(Long assignmentId);
    List<AssignmentRecipient> findByAssignmentIds(Collection<Long> assignmentIds);
    List<Long> findStudentIdsByAssignmentId(Long assignmentId);
    boolean exists(Long assignmentId, Long studentId);
    void deleteByAssignmentId(Long assignmentId);
}
