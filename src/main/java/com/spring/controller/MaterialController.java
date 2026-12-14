package com.spring.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.spring.dto.ClassroomDTO;
import com.spring.dto.MaterialDTO;
import com.spring.dto.UserDTO;
import com.spring.service.ClassroomService;
import com.spring.service.MaterialService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/material")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;
    private final ClassroomService classroomService;
    private final com.spring.service.TopicService topicService;

    @PostMapping("/create")
    public String createMaterial(
            @RequestParam("classroomId") Long classroomId,
            @RequestParam(value = "attachmentFiles", required = false) MultipartFile[] attachmentFiles,
            @RequestParam(value = "topic", required = false) String topic,
            @RequestParam(value = "published", required = false) String published,
            @RequestParam(value = "allStudents", defaultValue = "true") boolean allStudents,
            @RequestParam(value = "studentIds", required = false) List<Long> studentIds,
            @Valid @ModelAttribute("material") MaterialDTO materialDTO,
            BindingResult bindingResult,
            HttpSession session) {

        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof UserDTO)) {
            session.invalidate();
            return "redirect:/login";
        }
        UserDTO user = (UserDTO) sessionUser;

        ClassroomDTO classroom = classroomService.getClassroomById(classroomId);

        if (classroom == null || classroom.isArchived()
                || classroom.getTeacher() == null
                || !Objects.equals(classroom.getTeacher().getUserId(), user.getUserId())) {
            return "redirect:/classroom/dashboard";
        }

        String formUrl = "redirect:/classroom/dashboard?page=classroom&id="
                + classroomId + "&tab=material";

        if (bindingResult.hasErrors()) {
            return formUrl + "&error=invalidMaterial";
        }

        if (topic != null && !topic.isBlank() && topicService.getTopicsByClassroomId(classroomId, user.getUserId())
                .stream().noneMatch(t -> topic.equals(t.getTopicName()))) {
            return formUrl + "&error=invalidMaterial";
        }
        materialDTO.setTopic(topic);
        materialDTO.setAllStudents(allStudents);
        materialDTO.setRecipientIds(studentIds == null ? List.of() : studentIds);
        materialDTO.setPublished("on".equalsIgnoreCase(published) || "true".equalsIgnoreCase(published));

        List<MultipartFile> files = attachmentFiles == null ? List.of()
                : Arrays.stream(attachmentFiles).filter(f -> f != null && !f.isEmpty()).collect(Collectors.toList());
        try {
            materialService.saveMaterialWithFiles(materialDTO, classroomId, files);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return formUrl + "&error=invalidMaterial";
        }

        return "redirect:/classroom/dashboard?page=classroom&id="
                + classroomId + "&tab=classwork";
    }

    @PostMapping("/update")
    public String updateMaterial(
            @RequestParam("materialId") Integer materialId,
            @RequestParam("classroomId") Long classroomId,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "fileUrl", required = false) String fileUrl,
            @RequestParam(value = "topic", required = false) String topic,
            @RequestParam(value = "published", required = false) String published,
            HttpSession session) {

        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof UserDTO)) {
            session.invalidate();
            return "redirect:/login";
        }
        UserDTO user = (UserDTO) sessionUser;
        boolean pub = "on".equalsIgnoreCase(published) || "true".equalsIgnoreCase(published);
        try {
            materialService.updateMaterial(materialId, user.getUserId(), title, description, fileUrl, topic, pub);
        } catch (SecurityException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&error=classNotFound";
        } catch (IllegalArgumentException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&error=invalidMaterial";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&materialUpdated=1";
    }

    @PostMapping("/delete")
    public String deleteMaterial(
            @RequestParam("materialId") Integer materialId,
            @RequestParam("classroomId") Long classroomId,
            HttpSession session) {

        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof UserDTO)) {
            session.invalidate();
            return "redirect:/login";
        }
        UserDTO user = (UserDTO) sessionUser;
        try {
            materialService.deleteMaterial(materialId, user.getUserId());
        } catch (SecurityException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&error=classNotFound";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&materialDeleted=1";
    }

    @PostMapping("/attachment/delete")
    public String deleteAttachment(
            @RequestParam("attachmentId") Long attachmentId,
            @RequestParam("classroomId") Long classroomId,
            @RequestParam(value = "materialId", required = false) Integer materialId,
            HttpSession session) {
        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof UserDTO)) {
            session.invalidate();
            return "redirect:/login";
        }
        UserDTO user = (UserDTO) sessionUser;
        try {
            materialService.deleteAttachment(attachmentId, user.getUserId());
        } catch (SecurityException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&error=classNotFound";
        } catch (IllegalArgumentException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&error=invalidMaterial";
        }
        String redir = "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork";
        if (materialId != null) {
            redir += "&materialId=" + materialId;
        }
        return redir + "&materialUpdated=1";
    }

    @GetMapping("/download")
    public void downloadAttachment(
            @RequestParam("attachmentId") Long attachmentId,
            HttpSession session,
            HttpServletResponse response) throws IOException {

        Object sessionUser = session.getAttribute("loggedInUser");
        if (!(sessionUser instanceof UserDTO)) {
            response.sendRedirect(session.getServletContext().getContextPath() + "/login");
            return;
        }
        UserDTO user = (UserDTO) sessionUser;
        try {
            var info = materialService.resolveAttachmentForDownload(attachmentId, user.getUserId());
            Path dir = resolveStorageDir();
            Path target = dir.resolve(info.storedName()).normalize();
            if (!target.startsWith(dir.normalize()) || !Files.exists(target)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            String safeName = StringUtils.cleanPath(info.originalName() == null ? "download" : info.originalName());
            if (safeName.contains("..")) {
                safeName = "download";
            }
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + safeName.replace("\"", "_").replace("\r", "_").replace("\n", "_") + "\"");
            Files.copy(target, response.getOutputStream());
            response.flushBuffer();
        } catch (SecurityException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private Path resolveStorageDir() {
        String configured = System.getProperty("gc.material.upload.dir");
        if (configured != null && !configured.isBlank()) {
            return Paths.get(configured);
        }
        String userHome = System.getProperty("user.home");
        return Paths.get(userHome, ".googleclassroom", "uploads", "materials");
    }
}




