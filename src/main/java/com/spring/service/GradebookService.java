package com.spring.service;

import com.spring.dto.GradebookDTO;

public interface GradebookService {
    GradebookDTO buildGradebook(Long classroomId, Long requesterId);
}
