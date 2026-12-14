package com.spring.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.spring.dto.MaterialDTO;
import com.spring.entity.Classroom;
import com.spring.entity.Material;
import com.spring.entity.MaterialAttachment;
import com.spring.mapper.MaterialMapper;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.MaterialAttachmentRepository;
import com.spring.repository.MaterialRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class MaterialServiceImpl implements MaterialService {

    private static final long MAX_FILE_SIZE = 25L * 1024L * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx",
            "txt", "jpg", "jpeg", "png", "gif", "webp", "zip");
    private static final Set<String> ALLOWED_CONTENT_PREFIXES = Set.of(
            "application/", "image/", "text/");

    private final MaterialRepository materialRepository;
    private final NotificationService notificationService;
    private final MaterialAttachmentRepository materialAttachmentRepository;
    private final ClassroomRepository classroomRepository;
    private final MaterialMapper materialMapper;

    @Override
    public void saveMaterial(MaterialDTO materialDTO, Long classroomId) {
        saveMaterialWithFiles(materialDTO, classroomId, List.of());
    }

    @Override
    public void saveMaterialWithFiles(MaterialDTO materialDTO, Long classroomId, List<MultipartFile> files) {
        Classroom classroom = classroomRepository.findById(classroomId);
        if (classroom == null || classroom.isArchived()) {
            throw new IllegalArgumentException("Classroom unavailable");
        }

        Material material = materialMapper.toEntity(materialDTO);
        material.setMaterialId(null);
        material.setClassroom(classroom);
        if (!materialDTO.isAllStudents()) {
            List<Long> ids = materialDTO.getRecipientIds();
            if (ids == null || ids.isEmpty()) {
                throw new IllegalArgumentException("Select at least one student");
            }
            for (Long id : ids) {
                if (id == null || !classroomRepository.isMember(classroomId, id)) {
                    throw new IllegalArgumentException("Invalid student recipient");
                }
                material.getRecipientIds().add(id);
            }
        }
        materialRepository.save(material);

        if (files != null) {
            long total = files.stream().filter(java.util.Objects::nonNull).mapToLong(MultipartFile::getSize).sum();
            if (total > 100L * 1024L * 1024L) {
                throw new IllegalArgumentException("Combined files exceed 100 MB");
            }
            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) {
                    continue;
                }
                storeAttachment(material, file);
            }
        }
        if (material.isPublished()) notifyMaterialPublished(material);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialDTO> getMaterialsByClassroomId(Long classroomId) {
        return materialRepository.findByClassroomId(classroomId)
                .stream()
                .map(materialMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MaterialDTO getMaterialById(Integer materialId) {
        Material m = materialRepository.findById(materialId);
        return m == null ? null : materialMapper.toDto(m);
    }

    private boolean canView(Material material, Long userId) {
        if (material == null || userId == null || material.getClassroom() == null) return false;
        Classroom classroom = material.getClassroom();
        if (classroom.getTeacher() != null && userId.equals(classroom.getTeacher().getUserId())) return true;
        return material.isPublished()
                && classroomRepository.isMember(classroom.getClassroomId(), userId)
                && (material.getRecipientIds().isEmpty() || material.getRecipientIds().contains(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialDTO> getVisibleMaterials(Long classroomId, Long userId) {
        return materialRepository.findByClassroomId(classroomId).stream()
                .filter(m -> canView(m, userId)).map(materialMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MaterialDTO getVisibleMaterial(Integer materialId, Long userId) {
        Material material = materialRepository.findById(materialId);
        return canView(material, userId) ? materialMapper.toDto(material) : null;
    }

    @Override
    public void deleteMaterial(Integer materialId, Long teacherId) {
        Material material = materialRepository.findById(materialId);
        if (material == null) {
            return;
        }
        Classroom classroom = material.getClassroom();
        if (classroom == null || classroom.getTeacher() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {
            throw new SecurityException("Only the teacher can delete this material");
        }
        List<MaterialAttachment> atts = new ArrayList<>(
                materialAttachmentRepository.findByMaterialId(materialId));
        for (MaterialAttachment att : atts) {
            deleteStoredFile(att.getStoredName());
            materialAttachmentRepository.delete(att);
        }
        materialRepository.delete(material);
    }

    @Override
    public void updateMaterial(Integer materialId, Long teacherId, String title, String description, String fileUrl, String topic, boolean published) {
        Material material = materialRepository.findById(materialId);
        if (material == null) {
            throw new IllegalArgumentException("Material not found");
        }
        Classroom classroom = material.getClassroom();
        if (classroom == null || classroom.getTeacher() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {
            throw new SecurityException("Only the teacher can edit this material");
        }
        String t = title == null ? null : title.trim();
        if (t == null || t.isEmpty() || t.length() > 200) {
            throw new IllegalArgumentException("Invalid title");
        }
        material.setTitle(t);
        if (description != null && description.length() > 5000) {
            throw new IllegalArgumentException("Description too long");
        }
        material.setDescription(description == null || description.trim().isEmpty() ? null : description.trim());
        if (fileUrl != null && !fileUrl.isBlank()) {
            String u = fileUrl.trim();
            if (!u.startsWith("http://") && !u.startsWith("https://")) {
                throw new IllegalArgumentException("Invalid URL");
            }
            if (u.length() > 500) {
                throw new IllegalArgumentException("URL too long");
            }
            material.setFileUrl(u);
        } else {
            material.setFileUrl(null);
        }
        if (topic != null && topic.length() > 120) {
            throw new IllegalArgumentException("Topic too long");
        }
        material.setTopic(topic == null || topic.trim().isEmpty() ? null : topic.trim());
        boolean wasPublished = material.isPublished();
        material.setPublished(published);
        if (published && !wasPublished) notifyMaterialPublished(material);
        // Managed entity: Hibernate dirty checking persists edits.
    }

    @Override
    @Transactional(readOnly = true)
    public AttachmentDownload resolveAttachmentForDownload(Long attachmentId, Long userId) {
        var att = materialAttachmentRepository.findById(attachmentId);
        if (att == null || att.getMaterial() == null) {
            throw new IllegalArgumentException("Attachment not found");
        }
        Material material = att.getMaterial();
        Classroom classroom = material.getClassroom();
        if (classroom == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        if (!canView(material, userId)) {
            throw new SecurityException("Not allowed");
        }
        return new AttachmentDownload(
                classroom.getClassroomId(),
                att.getOriginalName(),
                att.getStoredName());
    }

    @Override
    public void deleteAttachment(Long attachmentId, Long teacherId) {
        var att = materialAttachmentRepository.findById(attachmentId);
        if (att == null || att.getMaterial() == null) {
            return;
        }
        Material material = att.getMaterial();
        Classroom classroom = material.getClassroom();
        if (classroom == null || classroom.getTeacher() == null
                || !classroom.getTeacher().getUserId().equals(teacherId)) {
            throw new SecurityException("Only the teacher can remove attachments");
        }
        deleteStoredFile(att.getStoredName());
        materialAttachmentRepository.delete(att);
    }

    private void storeAttachment(Material material, MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File too large (max 25MB)");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename());
        if (original.contains("..")) {
            throw new IllegalArgumentException("Invalid filename");
        }
        String ext = getExtension(original).toLowerCase(Locale.ROOT);
        if (ext.isEmpty() || !ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("File type not allowed");
        }
        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            String ct = contentType.toLowerCase(Locale.ROOT);
            boolean ok = ALLOWED_CONTENT_PREFIXES.stream().anyMatch(ct::startsWith)
                    || ct.equals("application/octet-stream");
            if (!ok) {
                throw new IllegalArgumentException("File content type not allowed");
            }
        }
        String stored = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dir = getStorageDir();
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(stored).normalize();
            if (!target.startsWith(dir.normalize())) {
                throw new IllegalArgumentException("Invalid storage path");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store file", e);
        }
        MaterialAttachment att = new MaterialAttachment();
        att.setMaterial(material);
        att.setOriginalName(original.length() > 255 ? original.substring(0, 255) : original);
        att.setStoredName(stored);
        att.setContentType(contentType != null && contentType.length() > 120 ? contentType.substring(0, 120) : contentType);
        att.setFileSize(file.getSize());
        materialAttachmentRepository.save(att);
    }

    private void deleteStoredFile(String storedName) {
        if (storedName == null || storedName.isBlank()) {
            return;
        }
        try {
            Path p = getStorageDir().resolve(storedName).normalize();
            Path dir = getStorageDir().normalize();
            if (p.startsWith(dir)) {
                Files.deleteIfExists(p);
            }
        } catch (IOException ignored) {
            // best effort
        }
    }

    private Path getStorageDir() {
        String configured = System.getProperty("gc.material.upload.dir");
        if (configured != null && !configured.isBlank()) {
            return Paths.get(configured);
        }
        String userHome = System.getProperty("user.home");
        return Paths.get(userHome, ".googleclassroom", "uploads", "materials");
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1);
    }
    private void notifyMaterialPublished(Material material) {
        Classroom c = material.getClassroom();
        Long cid = c.getClassroomId();
        String key = "material:" + material.getMaterialId() + ":published";
        String link = "/classroom/dashboard?page=classroom&id=" + cid + "&tab=classwork&materialId=" + material.getMaterialId();
        String message = "New material: " + material.getTitle();
        if (material.getRecipientIds().isEmpty()) {
            notificationService.notifyClassroomMembers(cid, c.getTeacher().getUserId(), "MATERIAL", material.getTitle(), message, link, key);
        } else {
            for (Long uid : material.getRecipientIds()) {
                if (classroomRepository.isMember(cid, uid)) notificationService.notifyUser(uid, cid, "MATERIAL", material.getTitle(), message, link, key);
            }
        }
    }
}








