package com.spring.repository;

import java.util.List;

import com.spring.entity.Material;

public interface MaterialRepository {

    void save(Material material);

    List<Material> findByClassroomId(Long classroomId);

    Material findById(Integer materialId);

    void delete(Material material);
}
