package com.spring.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.Material;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class MaterialRepositoryImpl implements MaterialRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(Material material) {
        sessionFactory.getCurrentSession().save(material);
    }

    @Override
    public List<Material> findByClassroomId(Long classroomId) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "SELECT DISTINCT m FROM Material m "
                      + "LEFT JOIN FETCH m.attachments "
                      + "WHERE m.classroom.classroomId = :classroomId "
                      + "ORDER BY m.createdAt DESC, m.materialId DESC",
                        Material.class)
                .setParameter("classroomId", classroomId)
                .getResultList();
    }

    @Override
    public Material findById(Integer materialId) {
        return sessionFactory.getCurrentSession().get(Material.class, materialId);
    }

    @Override
    public void delete(Material material) {
        sessionFactory.getCurrentSession().delete(material);
    }
}
