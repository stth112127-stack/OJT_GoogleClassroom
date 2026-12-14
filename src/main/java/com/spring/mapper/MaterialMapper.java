package com.spring.mapper;

import java.util.ArrayList;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.spring.dto.MaterialAttachmentDTO;
import com.spring.dto.MaterialDTO;
import com.spring.entity.Material;
import com.spring.entity.MaterialAttachment;

@Component
public class MaterialMapper {

    public Material toEntity(MaterialDTO dto) {
        if (dto == null) {
            return null;
        }
        Material entity = new Material();
        entity.setMaterialId(dto.getMaterialId());
        entity.setTitle(trim(dto.getTitle()));
        entity.setDescription(trimToNull(dto.getDescription()));
        entity.setFileUrl(trimToNull(dto.getFileUrl()));
        entity.setTopic(trimToNull(dto.getTopic()));
        entity.setPublished(dto.isPublished());
        return entity;
    }

    public MaterialDTO toDto(Material entity) {
        if (entity == null) {
            return null;
        }
        MaterialDTO dto = new MaterialDTO();
        dto.setMaterialId(entity.getMaterialId());
        if (entity.getClassroom() != null) {
            dto.setClassroomId(entity.getClassroom().getClassroomId());
        }
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setFileUrl(entity.getFileUrl());
        dto.setTopic(entity.getTopic());
        dto.setPublished(entity.isPublished());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setRecipientIds(new ArrayList<>(entity.getRecipientIds()));
        dto.setAllStudents(entity.getRecipientIds().isEmpty());
        if (entity.getAttachments() != null) {
            dto.setAttachments(entity.getAttachments().stream().map(this::toAttachmentDto).collect(Collectors.toList()));
        } else {
            dto.setAttachments(new ArrayList<>());
        }
        return dto;
    }

    private MaterialAttachmentDTO toAttachmentDto(MaterialAttachment a) {
        MaterialAttachmentDTO d = new MaterialAttachmentDTO();
        d.setAttachmentId(a.getAttachmentId());
        d.setOriginalName(a.getOriginalName());
        return d;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}




