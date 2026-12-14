package com.spring.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.spring.dto.MaterialDTO;

public interface MaterialService {

    void saveMaterial(MaterialDTO materialDTO, Long classroomId);

    void saveMaterialWithFiles(MaterialDTO materialDTO, Long classroomId, List<MultipartFile> files);

    List<MaterialDTO> getMaterialsByClassroomId(Long classroomId);

    MaterialDTO getMaterialById(Integer materialId);

    List<MaterialDTO> getVisibleMaterials(Long classroomId, Long userId);

    MaterialDTO getVisibleMaterial(Integer materialId, Long userId);

    void deleteMaterial(Integer materialId, Long teacherId);

    void updateMaterial(Integer materialId, Long teacherId, String title, String description, String fileUrl, String topic, boolean published);

    record AttachmentDownload(Long classroomId, String originalName, String storedName) {
    }

    AttachmentDownload resolveAttachmentForDownload(Long attachmentId, Long userId);

    void deleteAttachment(Long attachmentId, Long teacherId);
}




