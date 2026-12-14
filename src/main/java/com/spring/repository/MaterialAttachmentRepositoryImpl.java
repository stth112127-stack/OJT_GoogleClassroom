package com.spring.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import com.spring.entity.MaterialAttachment;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class MaterialAttachmentRepositoryImpl implements MaterialAttachmentRepository {

    private final SessionFactory sessionFactory;

    @Override
    public void save(MaterialAttachment attachment) {
        sessionFactory.getCurrentSession().save(attachment);
    }

    @Override
    public List<MaterialAttachment> findByMaterialId(Integer materialId) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "FROM MaterialAttachment ma WHERE ma.material.materialId = :mid ORDER BY ma.attachmentId ASC",
                        MaterialAttachment.class)
                .setParameter("mid", materialId)
                .getResultList();
    }

    @Override
    public MaterialAttachment findById(Long attachmentId) {
        return sessionFactory.getCurrentSession().get(MaterialAttachment.class, attachmentId);
    }

    @Override
    public void delete(MaterialAttachment attachment) {
        sessionFactory.getCurrentSession().delete(attachment);
    }
}
