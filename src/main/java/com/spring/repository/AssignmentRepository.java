package com.spring.repository;

import java.sql.Timestamp;
import java.util.List;

import com.spring.entity.Assignment;

public interface AssignmentRepository {

    void save(Assignment a);

    Assignment findById(Long id);

    List<Assignment> findByClassroomId(Long classroomId);

    List<Assignment> findScheduledReady(Timestamp now);

    void delete(Assignment a);

    // NEW: Lock assignment during submission/status update
    Assignment findByIdForUpdate(Long id);
}