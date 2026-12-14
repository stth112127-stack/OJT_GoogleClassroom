package com.spring.repository;

import java.util.Collection;
import java.util.List;

import com.spring.entity.AssignmentAttachment;

public interface AssignmentAttachmentRepository {
    void save(AssignmentAttachment attachment);
    AssignmentAttachment findById(Long id);
    List<AssignmentAttachment> findByAssignmentId(Long assignmentId);
    List<AssignmentAttachment> findByAssignmentIds(Collection<Long> assignmentIds);
    void delete(AssignmentAttachment attachment);
    void deleteByAssignmentId(Long assignmentId);
}
