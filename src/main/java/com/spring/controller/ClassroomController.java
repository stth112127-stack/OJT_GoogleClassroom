package com.spring.controller;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.spring.dto.AnnouncementCommentDTO;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.GradebookDTO;
import com.spring.dto.MaterialDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.service.AnnouncementService;
import com.spring.service.AssignmentService;
import com.spring.service.ClassroomService;
import com.spring.service.ClassInvitationService;
import com.spring.service.GradebookService;
import com.spring.service.MaterialService;
import com.spring.service.NotificationService;
import com.spring.service.SubmissionService;
import com.spring.service.TopicService;
import lombok.RequiredArgsConstructor;
@Controller
@RequestMapping("/classroom")
@RequiredArgsConstructor
public class ClassroomController {
    private final ClassroomService classroomService;
    private final MaterialService materialService;
    private final AnnouncementService announcementService;
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;
    private final TopicService topicService;
    private final GradebookService gradebookService;
    private final NotificationService notificationService;
    private final ClassInvitationService classInvitationService;
    @GetMapping("/dashboard")
    public String showDashboard(
            @RequestParam(value = "page", defaultValue = "home") String page,
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "tab", defaultValue = "stream") String tab,
            @RequestParam(value = "materialId", required = false) Integer materialId,
            @RequestParam(value = "view", required = false) String view,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "month", required = false) Integer month,
            @RequestParam(value = "classroomId", required = false) Long calendarClassId,
            HttpSession session,
            Model model) {
        UserDTO loggedInUser = getLoggedInUser(session);
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        List<ClassroomDTO> classrooms =
                classroomService.getClassesForUser(loggedInUser.getUserId());
        model.addAttribute("classrooms", classrooms);
        model.addAttribute("user", loggedInUser);
        if ("home".equals(page)) {
            model.addAttribute("myPendingInvitations",
                    classInvitationService.getPendingInvitations(loggedInUser.getUserId()));
        }
        try {
            model.addAttribute("unreadNotificationCount",
                    notificationService.unreadCount(loggedInUser.getUserId()));
        } catch (RuntimeException e) {
            model.addAttribute("unreadNotificationCount", 0L);
        }
        List<ClassroomDTO> teachingClasses = classrooms
                .stream()
                .filter(cls ->
                        !cls.isArchived() && cls.getTeacher() != null
                        && Objects.equals(
                                cls.getTeacher().getUserId(),
                                loggedInUser.getUserId()))
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute(
                "teachingClasses",
                teachingClasses);
        List<ClassroomDTO> enrolledClasses = classrooms.stream()
                .filter(cls -> !cls.isArchived() && cls.getTeacher() != null
                        && !Objects.equals(cls.getTeacher().getUserId(), loggedInUser.getUserId()))
                .collect(java.util.stream.Collectors.toList());
        boolean hasTeaching = !teachingClasses.isEmpty();
        boolean hasEnrolled = !enrolledClasses.isEmpty();
        String activeView = "";
        if ("enrolled".equals(view) && hasEnrolled) activeView = "enrolled";
        else if ("teaching".equals(view) && hasTeaching) activeView = "teaching";
        else if (hasTeaching) activeView = "teaching";
        else if (hasEnrolled) activeView = "enrolled";
        model.addAttribute("enrolledClasses", enrolledClasses);
        model.addAttribute("hasTeaching", hasTeaching);
        model.addAttribute("hasEnrolled", hasEnrolled);
        model.addAttribute("activeView", activeView);
        Map<Long, List<UserDTO>> announcementStudents =
                new HashMap<>();
        for (ClassroomDTO cls : teachingClasses) {
            announcementStudents.put(
                    cls.getClassroomId(),
                    classroomService.getClassroomStudents(
                            cls.getClassroomId(),
                            loggedInUser.getUserId()));
        }
        model.addAttribute(
                "announcementStudents",
                announcementStudents);
        populateAgenda(model, loggedInUser, classrooms, page, tab, year, month,
                calendarClassId);
        if ("home".equals(page)) {
            Object dueItems = model.asMap().get("homeDueItems");
            if (dueItems instanceof List<?>) {
                final boolean teachingView = "teaching".equals(activeView);
                model.addAttribute("homeDueItems", ((List<?>) dueItems).stream()
                        .filter(item -> item instanceof Map<?, ?>
                                && Objects.equals(((Map<?, ?>) item).get("teacher"), teachingView))
                        .collect(java.util.stream.Collectors.toList()));
            }
        }
        if ("classroom".equals(page)) {
            if (id == null) {
                return "redirect:/classroom/dashboard";
            }
            ClassroomDTO selectedClass = classrooms.stream()
                    .filter(cls -> Objects.equals(cls.getClassroomId(), id))
                    .findFirst()
                    .orElse(null);
            if (selectedClass == null) {
                // Distinguish a missing classroom from missing membership.
                ClassroomDTO existingClass = classroomService.getClassroomById(id);
                if (existingClass == null) {
                    return "redirect:/classroom/dashboard?error=classNotFound";
                }
                // Preserve access for authorized members of archived classrooms.
                try {
                    classroomService.getClassroomStudents(id, loggedInUser.getUserId());
                    selectedClass = existingClass;
                } catch (SecurityException e) {
                    return "redirect:/classroom/dashboard?error=joinRequired";
                }
            }
            boolean isTeacher = selectedClass.getTeacher() != null
                    && Objects.equals(
                            selectedClass.getTeacher().getUserId(),
                            loggedInUser.getUserId());
            if (!Arrays.asList("stream", "classwork", "people", "grades", "material")
                    .contains(tab)) {
                tab = "stream";
            }
            if (!isTeacher && ("material".equals(tab) || "grades".equals(tab))) {
                tab = "classwork";
            }
            model.addAttribute("selectedClass", selectedClass);
            model.addAttribute("isTeacher", isTeacher);
            model.addAttribute("activeTab", tab);
            if (isTeacher && "people".equals(tab)) {
                model.addAttribute("pendingInvitations",
                        classInvitationService.getClassroomInvitations(
                                selectedClass.getClassroomId(), loggedInUser.getUserId()));
            }
            model.addAttribute(
                    "topics",
                    topicService.getTopicsByClassroomId(
                            selectedClass.getClassroomId(),
                            loggedInUser.getUserId()
                    )
            );
            if (isTeacher && "material".equals(tab)) {
                Map<Long, List<com.spring.dto.TopicDTO>> materialTopics = new HashMap<>();
                for (ClassroomDTO cls : teachingClasses) {
                    materialTopics.put(cls.getClassroomId(), topicService.getTopicsByClassroomId(cls.getClassroomId(), loggedInUser.getUserId()));
                }
                model.addAttribute("materialTopics", materialTopics);
            }
            List<com.spring.dto.MaterialDTO> materialsList = materialService.getVisibleMaterials(selectedClass.getClassroomId(), loggedInUser.getUserId());
            model.addAttribute("materials", materialsList);
            try {
                List<com.spring.dto.AssignmentDTO> alist = assignmentService.listByClassroom(selectedClass.getClassroomId(), loggedInUser.getUserId());
                model.addAttribute("assignments", alist);
                if (!isTeacher) {
                    Map<Long, SubmissionDTO> mySubs = new HashMap<>();
                    for (AssignmentDTO ad : alist) {
                        try {
                            SubmissionDTO sd = submissionService.mySubmission(ad.getAssignmentId(), loggedInUser.getUserId());
                            if (sd != null) mySubs.put(ad.getAssignmentId(), sd);
                        } catch (Exception ex) { /* ignore */ }
                    }
                    model.addAttribute("mySubmissions", mySubs);
                } else {
                    model.addAttribute("mySubmissions", Map.of());
                }
                if ("grades".equals(tab)) {
                    Map<Long, List<SubmissionDTO>> allSubs = new HashMap<>();
                    if (isTeacher) {
                        for (AssignmentDTO ad : alist) {
                            try {
                                allSubs.put(ad.getAssignmentId(), submissionService.listForAssignment(ad.getAssignmentId(), loggedInUser.getUserId()));
                            } catch (Exception ex) {
                                allSubs.put(ad.getAssignmentId(), List.of());
                            }
                        }
                    }
                    model.addAttribute("assignmentSubmissions", allSubs);
                    try {
                        GradebookDTO book = gradebookService.buildGradebook(
                                selectedClass.getClassroomId(), loggedInUser.getUserId());
                        model.addAttribute("gradebook", book);
                    } catch (Exception ex) {
                        model.addAttribute("gradebook", null);
                    }
                } else {
                    model.addAttribute("assignmentSubmissions", Map.of());
                }
            } catch (Exception e) {
                model.addAttribute("assignments", List.of());
                model.addAttribute("mySubmissions", Map.of());
                model.addAttribute("assignmentSubmissions", Map.of());
            }
            try {
                List<com.spring.dto.AnnouncementDTO> anns = announcementService.listAnnouncements(selectedClass.getClassroomId(), loggedInUser.getUserId());
                model.addAttribute("announcements", anns);
                Map<Long, List<AnnouncementCommentDTO>> cmap = new HashMap<>();
                for (com.spring.dto.AnnouncementDTO a : anns) {
                    try { cmap.put(a.getAnnouncementId(), announcementService.listComments(a.getAnnouncementId(), loggedInUser.getUserId())); }
                    catch (Exception ex) { cmap.put(a.getAnnouncementId(), List.of()); }
                }
                model.addAttribute("announcementComments", cmap);
            } catch (Exception e) {
                model.addAttribute("announcements", List.of());
                model.addAttribute("announcementComments", Map.of());
            }
            if (materialId != null) {
                MaterialDTO md = materialService.getVisibleMaterial(materialId, loggedInUser.getUserId());
                if (md != null && md.getClassroomId() != null && md.getClassroomId().equals(selectedClass.getClassroomId())) {
                    if (isTeacher || md.isPublished()) {
                        model.addAttribute("selectedMaterial", md);
                    }
                }
            }
            try {
                model.addAttribute(
                        "students",
                        classroomService.getClassroomStudents(
                                selectedClass.getClassroomId(),
                                loggedInUser.getUserId()));
            } catch (Exception e) {
                model.addAttribute("students", List.of());
            }
        }
        return "dashboard";
    }
    // Form-based cancellation from the People page.
    @PostMapping("/invitation/cancel")
    public String cancelClassInvitation(
            @RequestParam("invitationId") Integer invitationId,
            @RequestParam("classroomId") Long classroomId,
            HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) return "redirect:/login";
        String target = "redirect:/classroom/dashboard?page=classroom&id="
                + classroomId + "&tab=people";
        try {
            classInvitationService.cancelInvitation(invitationId, user.getUserId());
            return target;
        } catch (SecurityException | IllegalArgumentException | IllegalStateException e) {
            return target + "&error=invitationFailed";
        }
    }

    @PostMapping("/create")
    public String createClass(
            @Valid @ModelAttribute("classroom") ClassroomDTO classroom,
            BindingResult bindingResult,
            HttpSession session) {
        UserDTO loggedInUser = getLoggedInUser(session);
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            return "redirect:/classroom/dashboard?error=invalidClass";
        }
        classroomService.saveClassroom(classroom, loggedInUser.getUserId());
        return "redirect:/classroom/dashboard";
    }
    @PostMapping("/join")
    public String joinClass(
            @RequestParam("classCode") String classCode,
            HttpSession session) {
        UserDTO loggedInUser = getLoggedInUser(session);
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        boolean success = classroomService.joinClassByCode(
                classCode.trim(),
                loggedInUser.getUserId());
        if (!success) {
            return "redirect:/classroom/dashboard?error=invalidCode";
        }
        return "redirect:/classroom/dashboard";
    }
    @PostMapping("/update")
    public String updateClass(
            @RequestParam("classroomId") Long classroomId,
            @RequestParam("className") String className,
            @RequestParam(value = "section", required = false) String section,
            @RequestParam(value = "subject", required = false) String subject,
            @RequestParam(value = "room", required = false) String room,
            HttpSession session) {
        UserDTO loggedInUser = getLoggedInUser(session);
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        String name = className == null ? "" : className.trim();
        if (name.isEmpty() || name.length() > 100) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream&error=invalidClass";
        }
        if ((section != null && section.trim().length() > 100)
                || (subject != null && subject.trim().length() > 100)
                || (room != null && room.trim().length() > 100)) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream&error=invalidClass";
        }
        ClassroomDTO dto = new ClassroomDTO();
        dto.setClassroomId(classroomId);
        dto.setClassName(name);
        dto.setSection(section);
        dto.setSubject(subject);
        dto.setRoom(room);
        try {
            classroomService.updateClassroom(dto, loggedInUser.getUserId());
        } catch (SecurityException e) {
            return "redirect:/classroom/dashboard?error=classNotFound";
        } catch (IllegalArgumentException e) {
            return "redirect:/classroom/dashboard?error=classNotFound";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream&updated=1";
    }
    @PostMapping("/reset-code")
    public String resetCode(
            @RequestParam("classroomId") Long classroomId,
            HttpSession session) {
        UserDTO loggedInUser = getLoggedInUser(session);
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        try {
            classroomService.resetClassCode(classroomId, loggedInUser.getUserId());
        } catch (SecurityException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream&error=classNotFound";
        } catch (IllegalArgumentException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream&error=classNotFound";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream&codeReset=1";
    }
    @PostMapping("/remove-members")
    public String removeMembers(
            @RequestParam("classroomId") Long classroomId,
            @RequestParam(value = "studentId", required = false) List<Long> studentIds,
            HttpSession session) {
        UserDTO loggedInUser = getLoggedInUser(session);
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        try {
            classroomService.removeStudentsFromClassroom(classroomId, loggedInUser.getUserId(), studentIds);
        } catch (SecurityException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=people&error=classNotFound";
        } catch (IllegalArgumentException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=people&error=classNotFound";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=people&memberRemoved=1";
    }
    @PostMapping("/unenroll")
    public String unenroll(
            @RequestParam("classroomId") Long classroomId,
            HttpSession session) {
        UserDTO loggedInUser = getLoggedInUser(session);
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        try {
            classroomService.unenrollFromClassroom(classroomId, loggedInUser.getUserId());
        } catch (SecurityException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&error=classNotFound";
        } catch (IllegalArgumentException e) {
            return "redirect:/classroom/dashboard?error=classNotFound";
        }
        return "redirect:/classroom/dashboard?unenrolled=1";
    }
    @GetMapping("/announcement/reuse")
    @org.springframework.web.bind.annotation.ResponseBody
    public org.springframework.http.ResponseEntity<?> reusableAnnouncements(
            @RequestParam("classroomId") Long classroomId, HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) return org.springframework.http.ResponseEntity.status(401).build();
        boolean owner = classroomService.getClassesForUser(user.getUserId()).stream()
                .anyMatch(cls -> Objects.equals(cls.getClassroomId(), classroomId)
                    && cls.getTeacher() != null
                    && Objects.equals(cls.getTeacher().getUserId(), user.getUserId()));
        if (!owner) return org.springframework.http.ResponseEntity.status(403).build();
        return org.springframework.http.ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(announcementService.listAnnouncements(classroomId, user.getUserId()));
    }
    @PostMapping("/announcement/create")
    public String createAnnouncement(
            @RequestParam("classroomId")
            Long classroomId,
            @RequestParam("content")
            String content,
            @RequestParam(
                    value = "linkUrl",
                    required = false)
            String linkUrl,
            @RequestParam(
                    value = "allStudents",
                    defaultValue = "true")
            boolean allStudents,
            @RequestParam(
                    value = "studentIds",
                    required = false)
            List<Long> studentIds,
            HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            announcementService.createAnnouncement(
                    classroomId,
                    user.getUserId(),
                    content,
                    linkUrl,
                    allStudents,
                    studentIds);
        } catch (SecurityException
                | IllegalArgumentException e) {
            return "redirect:/classroom/dashboard"
                    + "?page=classroom&id=" + classroomId
                    + "&tab=stream"
                    + "&error=invalidAnnouncement";
        }
        return "redirect:/classroom/dashboard"
                + "?page=classroom&id=" + classroomId
                + "&tab=stream"
                + "&announcementCreated=1";
    }
    @PostMapping("/announcement/delete")
    public String deleteAnnouncement(@RequestParam("announcementId") Long announcementId, @RequestParam("classroomId") Long classroomId, HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        try { announcementService.deleteAnnouncement(announcementId, u.getUserId()); } catch (Exception e) {}
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream";
    }
    @PostMapping("/announcement/comment")
    public String addComment(@RequestParam("announcementId") Long announcementId, @RequestParam("classroomId") Long classroomId, @RequestParam("content") String content, HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        try { announcementService.addComment(announcementId, u.getUserId(), content); } catch (Exception e) {}
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream";
    }
    @PostMapping("/announcement/comment/delete")
    public String deleteComment(@RequestParam("commentId") Long commentId, @RequestParam("classroomId") Long classroomId, HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        try { announcementService.deleteComment(commentId, u.getUserId()); } catch (Exception e) {}
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=stream";
    }
    @PostMapping("/assignment/create")
    public String createAssignment(@RequestParam("classroomId") Long classroomId,
                                   @RequestParam("title") String title,
                                   @RequestParam(value = "description", required = false) String description,
                                   @RequestParam(value = "topic", required = false) String topic,
                                   @RequestParam(value = "dueDate", required = false) String dueDate,
                                   @RequestParam(value = "maxPoints", required = false) String maxPoints,
                                   HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        java.sql.Timestamp due = null;
        if (dueDate != null && !dueDate.trim().isEmpty()) {
            try { due = java.sql.Timestamp.valueOf(dueDate.trim().replace("T", " ") + (dueDate.trim().length() == 16 ? ":00" : "")); }
            catch (Exception e) { due = null; }
        }
        Integer mp = null;
        if (maxPoints != null && !maxPoints.trim().isEmpty()) {
            try { mp = Integer.parseInt(maxPoints.trim()); } catch (Exception e) { mp = null; }
        }
        try {
            assignmentService.createAssignment(classroomId, u.getUserId(), title, description, topic, due, mp);
        } catch (Exception e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&error=invalidMaterial";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork";
    }
    @PostMapping("/assignment/delete")
    public String deleteAssignment(@RequestParam("assignmentId") Long assignmentId, @RequestParam("classroomId") Long classroomId, HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        try { assignmentService.deleteAssignment(assignmentId, u.getUserId()); } catch (Exception e) {}
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork";
    }
    @PostMapping("/assignment/submit")
    public String submitAssignment(@RequestParam("assignmentId") Long assignmentId,
                                   @RequestParam("classroomId") Long classroomId,
                                   @RequestParam(value = "file", required = false) org.springframework.web.multipart.MultipartFile file,
                                   @RequestParam(value = "textAnswer", required = false) String textAnswer,
                                   @RequestParam(value = "linkUrl", required = false) String linkUrl,
                                   HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        try {
            submissionService.turnIn(assignmentId, u.getUserId(), file, textAnswer, linkUrl);
        } catch (Exception e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&error=submitFailed";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&materialUpdated=1";
    }
    @PostMapping("/assignment/unsubmit")
    public String unsubmitAssignment(@RequestParam("assignmentId") Long assignmentId,
                                     @RequestParam("classroomId") Long classroomId,
                                     HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        try {
            submissionService.unsubmit(assignmentId, u.getUserId());
        } catch (Exception e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&error=unsubmitFailed";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=classwork&materialUpdated=1";
    }
    @PostMapping("/assignment/return")
    public String returnSubmission(@RequestParam("submissionId") Long submissionId,
                                   @RequestParam("classroomId") Long classroomId,
                                   @RequestParam(value = "grade", required = false) String grade,
                                   @RequestParam(value = "feedback", required = false) String feedback,
                                   HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        Integer g = null;
        if (grade != null && !grade.trim().isEmpty()) {
            try { g = Integer.parseInt(grade.trim()); } catch (Exception e) { g = null; }
        }
        try {
            submissionService.returnWork(submissionId, u.getUserId(), g, feedback);
        } catch (Exception e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=grades&error=gradeFailed";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=grades&materialUpdated=1";
    }
    @PostMapping("/assignment/grade")
    public String gradeSubmission(@RequestParam("submissionId") Long submissionId,
                                  @RequestParam("classroomId") Long classroomId,
                                  @RequestParam(value = "grade", required = false) String grade,
                                  @RequestParam(value = "feedback", required = false) String feedback,
                                  HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) return "redirect:/login";
        Integer g = null;
        if (grade != null && !grade.trim().isEmpty()) {
            try { g = Integer.parseInt(grade.trim()); } catch (Exception e) { g = null; }
        }
        try {
            submissionService.gradeSubmission(submissionId, u.getUserId(), g, feedback);
        } catch (Exception e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=grades&error=invalidMaterial";
        }
        return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId + "&tab=grades&materialUpdated=1";
    }
    @GetMapping("/assignment/submission-download")
    public void downloadSubmission(@RequestParam("submissionId") Long submissionId,
                                   HttpSession session,
                                   javax.servlet.http.HttpServletResponse response) throws java.io.IOException {
        UserDTO u = getLoggedInUser(session);
        if (u == null) {
            response.sendRedirect(session.getServletContext().getContextPath() + "/login");
            return;
        }
        try {
            var info = submissionService.resolveDownload(submissionId, u.getUserId());
            java.nio.file.Path dir;
            String configured = System.getProperty("gc.submission.upload.dir");
            if (configured != null && !configured.isBlank()) {
                dir = java.nio.file.Paths.get(configured);
            } else {
                dir = java.nio.file.Paths.get(System.getProperty("user.home"), ".googleclassroom", "uploads", "submissions");
            }
            java.nio.file.Path target = dir.resolve(info.storedName()).normalize();
            if (!target.startsWith(dir.normalize()) || !java.nio.file.Files.exists(target)) {
                response.sendError(javax.servlet.http.HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            String safeName = org.springframework.util.StringUtils.cleanPath(info.originalName());
            if (safeName.contains("..")) safeName = "download";
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + safeName.replace("\"", "_") + "\"");
            java.nio.file.Files.copy(target, response.getOutputStream());
            response.flushBuffer();
        } catch (SecurityException e) {
            response.sendError(javax.servlet.http.HttpServletResponse.SC_FORBIDDEN);
        } catch (IllegalArgumentException e) {
            response.sendError(javax.servlet.http.HttpServletResponse.SC_NOT_FOUND);
        }
    }
    // ------------------------------------------------------------------
    // Aggregate panels: home, to-do, to-review, calendar, archive
    // ------------------------------------------------------------------
    private void populateAgenda(Model model, UserDTO user, List<ClassroomDTO> classrooms,
                                String page, String tab, Integer year, Integer month,
                                Long calendarClassId) {
        List<Map<String, Object>> todoItems = new ArrayList<>();
        List<Map<String, Object>> reviewItems = new ArrayList<>();
        List<Map<String, Object>> homeItems = new ArrayList<>();
        List<Map<String, Object>> calendarEvents = new ArrayList<>();
        java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
        java.sql.Timestamp weekAhead = new java.sql.Timestamp(
                System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L);
        for (ClassroomDTO cls : classrooms) {
            if (cls.isArchived()) {
                continue;
            }
            boolean teacher = cls.getTeacher() != null
                    && Objects.equals(cls.getTeacher().getUserId(), user.getUserId());
            List<AssignmentDTO> items;
            try {
                items = assignmentService.listByClassroom(cls.getClassroomId(), user.getUserId());
            } catch (RuntimeException e) {
                continue;
            }
            for (AssignmentDTO dto : items) {
                if (!dto.isPublished()) {
                    continue;
                }
                if (dto.getDueDate() != null
                        && !dto.getDueDate().before(now)
                        && !dto.getDueDate().after(weekAhead)) {
                    Map<String, Object> home = new LinkedHashMap<>();
                    home.put("classroomId", cls.getClassroomId());
                    home.put("classroomName", cls.getClassName());
                    home.put("assignmentId", dto.getAssignmentId());
                    home.put("title", dto.getTitle());
                    home.put("dueDate", dto.getDueDate());
                    home.put("type", dto.getClassworkType());
                    home.put("teacher", teacher);
                    homeItems.add(home);
                }
                if (dto.getDueDate() != null) {
                    Map<String, Object> event = new LinkedHashMap<>();
                    event.put("classroomId", cls.getClassroomId());
                    event.put("classroomName", cls.getClassName());
                    event.put("assignmentId", dto.getAssignmentId());
                    event.put("title", dto.getTitle());
                    event.put("dueDate", dto.getDueDate());
                    event.put("type", dto.getClassworkType());
                    calendarEvents.add(event);
                }
                if (teacher) {
                    if (dto.getToReviewCount() > 0) {
                        Map<String, Object> review = new LinkedHashMap<>();
                        review.put("classroomId", cls.getClassroomId());
                        review.put("classroomName", cls.getClassName());
                        review.put("assignmentId", dto.getAssignmentId());
                        review.put("title", dto.getTitle());
                        review.put("count", dto.getToReviewCount());
                        review.put("dueDate", dto.getDueDate());
                        review.put("type", dto.getClassworkType());
                        reviewItems.add(review);
                    }
                } else {
                    SubmissionDTO mine = null;
                    try {
                        mine = submissionService.mySubmission(dto.getAssignmentId(), user.getUserId());
                    } catch (RuntimeException ignored) {
                        // still list as to-do
                    }
                    boolean turnedIn = mine != null && mine.isTurnedIn();
                    if (!turnedIn) {
                        Map<String, Object> todo = new LinkedHashMap<>();
                        todo.put("classroomId", cls.getClassroomId());
                        todo.put("classroomName", cls.getClassName());
                        todo.put("assignmentId", dto.getAssignmentId());
                        todo.put("title", dto.getTitle());
                        todo.put("dueDate", dto.getDueDate());
                        todo.put("type", dto.getClassworkType());
                        todo.put("missing", dto.getDueDate() != null && dto.getDueDate().before(now));
                        todoItems.add(todo);
                    }
                }
            }
        }
        model.addAttribute("todoItems", todoItems);
        model.addAttribute("reviewItems", reviewItems);
        model.addAttribute("homeDueItems", homeItems);
        if ("calendar".equals(page)) {
            java.time.LocalDate today = java.time.LocalDate.now();
            int y = year == null ? today.getYear() : year;
            int m = month == null ? today.getMonthValue() : month;
            if (m < 1) m = 1;
            if (m > 12) m = 12;
            java.time.YearMonth ym = java.time.YearMonth.of(y, m);
            Map<Integer, List<Map<String, Object>>> byDay = new HashMap<>();
            for (Map<String, Object> event : calendarEvents) {
                if (calendarClassId != null
                        && !Objects.equals(calendarClassId, event.get("classroomId"))) {
                    continue;
                }
                java.sql.Timestamp due = (java.sql.Timestamp) event.get("dueDate");
                java.time.LocalDate date = due.toLocalDateTime().toLocalDate();
                if (date.getYear() == y && date.getMonthValue() == m) {
                    byDay.computeIfAbsent(date.getDayOfMonth(), k -> new ArrayList<>()).add(event);
                }
            }
            int leading = ym.atDay(1).getDayOfWeek().getValue() % 7;
            List<Map<String, Object>> cells = new ArrayList<>();
            for (int i = 0; i < leading; i++) {
                Map<String, Object> cell = new LinkedHashMap<>();
                cell.put("inMonth", false);
                cells.add(cell);
            }
            for (int day = 1; day <= ym.lengthOfMonth(); day++) {
                Map<String, Object> cell = new LinkedHashMap<>();
                cell.put("inMonth", true);
                cell.put("day", day);
                cell.put("today", y == today.getYear() && m == today.getMonthValue()
                        && day == today.getDayOfMonth());
                List<Map<String, Object>> events = byDay.getOrDefault(day, List.of());
                cell.put("events", events);
                cells.add(cell);
            }
            while (cells.size() % 7 != 0) {
                Map<String, Object> cell = new LinkedHashMap<>();
                cell.put("inMonth", false);
                cells.add(cell);
            }
            java.time.YearMonth prev = ym.minusMonths(1);
            java.time.YearMonth next = ym.plusMonths(1);
            model.addAttribute("calendarCells", cells);
            model.addAttribute("calendarYear", y);
            model.addAttribute("calendarMonth", m);
            model.addAttribute("calendarMonthLabel", ym.getMonth()
                    .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH)
                    + " " + y);
            model.addAttribute("calendarPrevYear", prev.getYear());
            model.addAttribute("calendarPrevMonth", prev.getMonthValue());
            model.addAttribute("calendarNextYear", next.getYear());
            model.addAttribute("calendarNextMonth", next.getMonthValue());
            model.addAttribute("calendarClassId", calendarClassId);
        }
        if ("archived".equals(page)) {
            model.addAttribute("archivedClasses",
                    classroomService.getArchivedClassesForUser(user.getUserId()));
        }
    }
    @PostMapping("/archive")
    public String archive(@RequestParam("classroomId") Long classroomId, HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            classroomService.archiveClassroom(classroomId, user.getUserId());
        } catch (RuntimeException e) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroomId
                    + "&tab=stream&error=archiveFailed";
        }
        return "redirect:/classroom/dashboard?archived=1";
    }
    @PostMapping("/unarchive")
    public String unarchive(@RequestParam("classroomId") Long classroomId, HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            classroomService.unarchiveClassroom(classroomId, user.getUserId());
        } catch (RuntimeException e) {
            return "redirect:/classroom/dashboard?page=archived&error=unarchiveFailed";
        }
        return "redirect:/classroom/dashboard?page=archived&unarchived=1";
    }
    private UserDTO getLoggedInUser(HttpSession session) {
        Object value = session.getAttribute("loggedInUser");
        if (value instanceof UserDTO) {
            return (UserDTO) value;
        }
        if (value != null) {
            session.invalidate();
        }
        return null;
    }
    @PostMapping("/toggle-code")
    public String toggleClassCode(
            @RequestParam("classroomId") Long classroomId,
            @RequestParam("enabled") boolean enabled,
            HttpSession session) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) {
            return "redirect:/login";
        }
        try {
            classroomService.setClassCodeEnabled(
                    classroomId,
                    u.getUserId(),
                    enabled);
        } catch (SecurityException | IllegalArgumentException e) {
            return "redirect:/classroom/dashboard?error=classNotFound";
        }
        return "redirect:/classroom/dashboard?page=classroom&id="
                + classroomId + "&tab=stream";
    }
    @GetMapping("/invite")
    public String inviteClass(
            @RequestParam("classCode") String classCode,
            HttpSession session, Model model,
            javax.servlet.http.HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        String code = classCode.trim();
        if (code.length() > 100) return "redirect:/classroom/dashboard?error=invalidCode";
        UserDTO u = getLoggedInUser(session);
        if (u == null) {
            session.setAttribute("pendingInviteCode", code);
            return "redirect:/login";
        }
        ClassroomDTO classroom = classroomService.findValidInvite(code);
        model.addAttribute("inviteUser", u);
        model.addAttribute("inviteCode", code);
        if (classroom == null) {
            model.addAttribute("inviteError", "This class invite link is invalid or has expired.");
        } else if (classroomService.getClassesForUser(u.getUserId()).stream()
                .anyMatch(c -> Objects.equals(c.getClassroomId(), classroom.getClassroomId()))) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroom.getClassroomId() + "&tab=stream";
        } else {
            model.addAttribute("inviteClassroom", classroom);
        }
        return "classroom-invite";
    }

    @PostMapping("/invite/join")
    public String joinFromInvite(@RequestParam("classCode") String classCode,
            HttpSession session, org.springframework.web.servlet.mvc.support.RedirectAttributes redirect) {
        UserDTO u = getLoggedInUser(session);
        if (u == null) {
            if (classCode.length() <= 100) session.setAttribute("pendingInviteCode", classCode.trim());
            return "redirect:/login";
        }
        ClassroomDTO classroom = classroomService.findValidInvite(classCode);
        if (classroom != null && (classroomService.getClassesForUser(u.getUserId()).stream()
                .anyMatch(c -> Objects.equals(c.getClassroomId(), classroom.getClassroomId()))
                || classroomService.joinClassByCode(classCode, u.getUserId()))) {
            return "redirect:/classroom/dashboard?page=classroom&id=" + classroom.getClassroomId() + "&tab=stream";
        }
        redirect.addAttribute("classCode", classCode);
        redirect.addFlashAttribute("joinError", "Unable to join this class. The invite may no longer be valid.");
        return "redirect:/classroom/invite";
    }

    @PostMapping("/invite/switch-account")
    public String switchInviteAccount(@RequestParam("classCode") String classCode,
            javax.servlet.http.HttpServletRequest request) {
        HttpSession current = request.getSession(false);
        if (current != null) current.invalidate();
        if (classCode.length() <= 100) request.getSession(true).setAttribute("pendingInviteCode", classCode.trim());
        return "redirect:/login";
    }
}












