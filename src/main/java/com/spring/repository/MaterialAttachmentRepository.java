package com.spring.repository;

import java.util.List;

import com.spring.entity.MaterialAttachment;

public interface MaterialAttachmentRepository {

    void save(MaterialAttachment attachment);

    List<MaterialAttachment> findByMaterialId(Integer materialId);

    MaterialAttachment findById(Long attachmentId);

    void delete(MaterialAttachment attachment);
}
