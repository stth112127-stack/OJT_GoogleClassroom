package com.spring.controller;



import java.io.IOException;

import java.nio.file.Files;

import java.nio.file.Path;

import java.nio.file.Paths;

import java.util.ArrayList;

import java.util.HashMap;

import java.util.List;

import java.util.Map;

import java.util.Objects;

import java.util.Set;

import java.util.stream.Collectors;



import javax.servlet.http.HttpServletResponse;

import javax.servlet.http.HttpSession;



import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.ResponseBody;

import org.springframework.web.multipart.MultipartFile;



import com.spring.dto.AssignmentDTO;

import com.spring.dto.ClassroomDTO;

import com.spring.dto.ClassworkForm;

import com.spring.dto.QuestionResponseDTO;

import com.spring.dto.QuizAttemptDTO;

import com.spring.dto.SubmissionDTO;

import com.spring.dto.UserDTO;



import com.spring.service.AssignmentService;

import com.spring.service.ClassroomService;

import com.spring.service.ClassworkCommentService;

import com.spring.service.QuestionService;

import com.spring.service.QuizService;

import com.spring.service.SubmissionService;

import com.spring.service.TopicService;



import lombok.RequiredArgsConstructor;
import javax.validation.Valid;
import org.springframework.validation.BindingResult;



@Controller

@RequestMapping("/classroom/classwork")

@RequiredArgsConstructor

public class ClassworkController {



    private final AssignmentService assignmentService;

    private final ClassroomService classroomService;

    private final ClassworkCommentService commentService;

    private final SubmissionService submissionService;

    private final QuizService quizService;

    private final QuestionService questionService;

    private final TopicService topicService;



    @GetMapping

    public String detail(

            @RequestParam("id") Long id,

            @RequestParam(value = "view",

                    defaultValue = "instructions") String view,

            HttpSession session,

            Model model) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        AssignmentDTO classwork;



        try {

            classwork = assignmentService.getDetail(

                    id, user.getUserId());



        } catch (SecurityException |

                 IllegalArgumentException e) {



            return "redirect:/classroom/dashboard"

                    + "?error=classNotFound";

        }



        ClassroomDTO classroom =

                classroomService.getClassroomById(

                        classwork.getClassroomId());



        if (classroom == null) {

            return "redirect:/classroom/dashboard"

                    + "?error=classNotFound";

        }



        boolean teacher =

                classroom.getTeacher() != null

                && Objects.equals(

                        classroom.getTeacher().getUserId(),

                        user.getUserId());





        if (!teacher) {



            if (!classwork.isPublished()) {

                return "redirect:/classroom/dashboard"

                        + "?error=classNotFound";

            }



            if (classwork.getRecipientIds() != null

                    && !classwork.getRecipientIds().isEmpty()

                    && !classwork.getRecipientIds()

                            .contains(user.getUserId())) {



                return "redirect:/classroom/dashboard"

                        + "?error=classNotFound";

            }

        }



        String activeView =

                teacher && "work".equals(view)

                        ? "work"

                        : "instructions";



        model.addAttribute("user", user);

        List<ClassroomDTO> allClasses = classroomService.getClassesForUser(user.getUserId());

        List<ClassroomDTO> teachingClasses = allClasses.stream().filter(c -> !c.isArchived())

                .filter(c -> c.getTeacher() != null && Objects.equals(c.getTeacher().getUserId(), user.getUserId())).collect(Collectors.toList());

        List<ClassroomDTO> enrolledClasses = allClasses.stream().filter(c -> !c.isArchived())

                .filter(c -> c.getTeacher() != null && !Objects.equals(c.getTeacher().getUserId(), user.getUserId())).collect(Collectors.toList());

        model.addAttribute("teachingClasses", teachingClasses);

        model.addAttribute("enrolledClasses", enrolledClasses);



        model.addAttribute("classwork", classwork);

        model.addAttribute("selectedClass", classroom);

        model.addAttribute("isTeacher", teacher);

        model.addAttribute("activeView", activeView);



        model.addAttribute(

                "classUrl",

                "/classroom/dashboard?page=classroom&id="

                        + classwork.getClassroomId());



        // Public comments only

        model.addAttribute(

                "comments",

                commentService.listComments(

                        id,

                        user.getUserId(),

                        teacher)

                        .stream()

                        .filter(comment ->

                                !comment.isPrivateComment())

                        .collect(Collectors.toList()));



        try {



            model.addAttribute(

                    "topics",

                    topicService.getTopicsByClassroomId(

                            classwork.getClassroomId(),

                            user.getUserId()));



        } catch (RuntimeException e) {



            model.addAttribute("topics", List.of());

        }




        if (teacher) {



            List<UserDTO> students =

                    classroomService.getClassroomStudents(

                            classwork.getClassroomId(),

                            user.getUserId());



            model.addAttribute("students", students);



            // Only assigned students

            List<UserDTO> assignedStudents =

                    new ArrayList<>(students);



            if (classwork.getRecipientIds() != null

                    && !classwork.getRecipientIds().isEmpty()) {



                assignedStudents =

                        assignedStudents.stream()

                        .filter(student ->

                                classwork.getRecipientIds()

                                        .contains(

                                                student.getUserId()))

                        .collect(Collectors.toList());

            }



            Set<Long> assignedIds =

                    assignedStudents.stream()

                    .map(UserDTO::getUserId)

                    .collect(Collectors.toSet());



            // Real submissions from database

            List<SubmissionDTO> submissions =

                    submissionService.listForAssignment(

                            id,

                            user.getUserId())

                    .stream()

                    .filter(sub ->

                            assignedIds.contains(

                                    sub.getStudentId()))

                    .collect(Collectors.toList());



            Map<Long, SubmissionDTO> byStudent =

                    new HashMap<>();



            for (SubmissionDTO sub : submissions) {



                byStudent.put(

                        sub.getStudentId(),

                        sub);

            }



            if (classwork.isAssignment()) {
                byStudent.entrySet().removeIf(e -> !e.getValue().isTurnedIn());
                assignedStudents = assignedStudents.stream()
                    .filter(student -> byStudent.containsKey(student.getUserId()))
                    .collect(Collectors.toList());
                submissions = new ArrayList<>(byStudent.values());
            }
            int assignedCount = assignedStudents.size();



            int turnedInCount = 0;

            int gradedCount = 0;

            int returnedCount = 0;

            int toReviewCount = 0;



            for (SubmissionDTO sub : byStudent.values()) {



                if (sub.isTurnedIn()) {

                    turnedInCount++;

                }



                if (sub.getGrade() != null) {

                    gradedCount++;

                }



                if ("RETURNED".equals(sub.getStatus())) {

                    returnedCount++;

                }



                if ("TURNED_IN".equals(sub.getStatus())) {

                    toReviewCount++;

                }

            }



            int notTurnedInCount =

                    Math.max(

                            0,

                            assignedCount - turnedInCount);



            model.addAttribute(

                    "assignedStudents",

                    assignedStudents);



            model.addAttribute(

                    "submissions",

                    submissions);



            model.addAttribute(

                    "submissionByStudent",

                    byStudent);



            model.addAttribute(

                    "assignedCount",

                    assignedCount);



            model.addAttribute(

                    "turnedInCount",

                    turnedInCount);



            model.addAttribute(

                    "gradedCount",

                    gradedCount);



            model.addAttribute(

                    "returnedCount",

                    returnedCount);



            model.addAttribute(

                    "toReviewCount",

                    toReviewCount);



            model.addAttribute(

                    "notTurnedInCount",

                    notTurnedInCount);



            // Preserve quiz/question statistics

            if (classwork.isAssignment()) {



                classwork.setAssignedCount(assignedCount);

                classwork.setTurnedInCount(turnedInCount);

                classwork.setGradedCount(gradedCount);

                classwork.setToReviewCount(toReviewCount);

            }



            // Existing Quiz

            if (classwork.isQuiz()) {



                model.addAttribute(

                        "attempts",

                        quizService.listAttempts(

                                id,

                                user.getUserId()));

            }



            // Existing Question

            if (classwork.isQuestion()) {



                model.addAttribute(

                        "responses",

                        questionService.listResponses(

                                id,

                                user.getUserId()));

            }



        } else {





            SubmissionDTO mine =

                    submissionService.mySubmission(

                            id,

                            user.getUserId());



            model.addAttribute("mySubmission", mine);



            String myStatus = "ASSIGNED";



            if (mine != null && mine.getStatus() != null) {

                myStatus = mine.getStatus();

            }



            model.addAttribute("myStatus", myStatus);



            model.addAttribute(

                    "students",

                    List.of());



            model.addAttribute(

                    "assignedStudents",

                    List.of());



            if (classwork.isQuiz()) {



                QuizAttemptDTO attempt =

                        quizService.myAttempt(

                                id,

                                user.getUserId());



                model.addAttribute(

                        "myAttempt",

                        attempt);

            }



            if (classwork.isQuestion()) {



                QuestionResponseDTO response =

                        questionService.myResponse(

                                id,

                                user.getUserId());



                model.addAttribute(

                        "myResponse",

                        response);

            }

        }



        return "classwork-detail";

    }





    @PostMapping("/accepting-submissions")
    public String acceptingSubmissions(@RequestParam("assignmentId") Long id,
            @RequestParam("enabled") boolean enabled, HttpSession session) {
        UserDTO user = getLoggedInUser(session);
        if (user == null) return "redirect:/login";
        assignmentService.setAcceptingSubmissions(id, user.getUserId(), enabled);
        return "redirect:/classroom/classwork?id=" + id + "&view=work";
    }

    @PostMapping("/review")

    public String review(

            @RequestParam("assignmentId") Long assignmentId,

            @RequestParam("submissionId") Long submissionId,

            @RequestParam(value = "grade",

                    required = false) Integer grade,

            @RequestParam(value = "feedback",

                    required = false) String feedback,

            @RequestParam("operation") String operation,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        String target =

                "redirect:/classroom/classwork?id="

                        + assignmentId

                        + "&view=work";



        try {



            AssignmentDTO assignment =

                    assignmentService.getDetail(

                            assignmentId,

                            user.getUserId());



            ClassroomDTO classroom =

                    classroomService.getClassroomById(

                            assignment.getClassroomId());



            if (classroom == null

                    || classroom.getTeacher() == null

                    || !Objects.equals(

                            classroom.getTeacher().getUserId(),

                            user.getUserId())) {



                throw new SecurityException(

                        "Teacher permission required");

            }



            SubmissionDTO sub =

                    submissionService.getById(

                            submissionId,

                            user.getUserId());



            if (sub == null

                    || !Objects.equals(

                            sub.getAssignmentId(),

                            assignmentId)

                    || !sub.isTurnedIn()) {



                throw new IllegalArgumentException(

                        "Invalid submission");

            }



            if (assignment.getRecipientIds() != null

                    && !assignment.getRecipientIds().isEmpty()

                    && !assignment.getRecipientIds()

                            .contains(sub.getStudentId())) {



                throw new SecurityException(

                        "Student is not assigned");

            }



            if (grade != null) {



                if (grade < 0) {

                    throw new IllegalArgumentException(

                            "Invalid grade");

                }



                if (assignment.getMaxPoints() == null

                        || grade > assignment.getMaxPoints()) {



                    throw new IllegalArgumentException(

                            "Invalid grade");

                }

            }



            if ("return".equals(operation)) {



                submissionService.returnWork(

                        submissionId,

                        user.getUserId(),

                        grade,

                        feedback);



            } else if ("grade".equals(operation)) {



                submissionService.gradeSubmission(

                        submissionId,

                        user.getUserId(),

                        grade,

                        feedback);



            } else {



                throw new IllegalArgumentException(

                        "Invalid operation");

            }



            return target + "&updated=1&studentId=" + sub.getStudentId();



        } catch (RuntimeException e) {



            return target + "&error=gradeFailed";

        }

    }



    // ==========================================

    // CREATE CLASSWORK

    // ==========================================



    @PostMapping("/create")
    public String create(
            @Valid @ModelAttribute("form") ClassworkForm form,
            BindingResult result,
            @RequestParam(value = "files", required = false)
            List<MultipartFile> files,
            HttpSession session) {

        UserDTO user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        // Validation
        if (result.hasErrors()) {
            return "redirect:/classroom/dashboard"
                    + "?page=classroom&id="
                    + form.getClassroomId()
                    + "&tab=classwork"
                    + "&error=invalidPoints";
        }

        try {
            assignmentService.createClasswork(
                    form,
                    user.getUserId(),
                    files == null ? List.of() : files);

        } catch (RuntimeException e) {
            return "redirect:/classroom/dashboard"
                    + "?page=classroom&id="
                    + form.getClassroomId()
                    + "&tab=classwork"
                    + "&error=classworkFailed";
        }

        return "redirect:/classroom/dashboard"
                + "?page=classroom&id="
                + form.getClassroomId()
                + "&tab=classwork&materialUpdated=1";
    }

  


    @PostMapping("/update")
    public String update(
            @RequestParam("assignmentId") Long assignmentId,
            @Valid @ModelAttribute("form") ClassworkForm form,
            BindingResult result,
            HttpSession session) {

        UserDTO user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        // Validation
        if (result.hasErrors()) {
            return "redirect:/classroom/classwork?id="
                    + assignmentId
                    + "&error=invalidPoints";
        }

        try {
            assignmentService.updateClasswork(
                    assignmentId,
                    form,
                    user.getUserId());

        } catch (RuntimeException e) {
            return "redirect:/classroom/classwork?id="
                    + assignmentId
                    + "&error=classworkFailed";
        }

        return "redirect:/classroom/classwork?id="
                + assignmentId
                + "&updated=1";
    }





    @PostMapping("/publish")

    public String publish(

            @RequestParam("assignmentId") Long assignmentId,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        try {



            assignmentService.publishNow(

                    assignmentId,

                    user.getUserId());



        } catch (RuntimeException e) {



            return "redirect:/classroom/classwork?id="

                    + assignmentId

                    + "&error=publishFailed";

        }



        return "redirect:/classroom/classwork?id="

                + assignmentId

                + "&updated=1";

    }



    // ==========================================

    // DELETE

    // ==========================================



    @PostMapping("/delete")

    public String delete(

            @RequestParam("assignmentId") Long assignmentId,

            @RequestParam(value = "classroomId",

                    required = false) Long classroomId,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        try {



            assignmentService.deleteAssignment(

                    assignmentId,

                    user.getUserId());



        } catch (RuntimeException e) {



            return "redirect:/classroom/classwork?id="

                    + assignmentId

                    + "&error=classworkFailed";

        }



        if (classroomId == null) {

            return "redirect:/classroom/dashboard";

        }



        return "redirect:/classroom/dashboard"

                + "?page=classroom&id="

                + classroomId

                + "&tab=classwork";

    }





    @PostMapping("/attachment/add")

    public String addAttachment(

            @RequestParam("assignmentId") Long assignmentId,

            @RequestParam(value = "file",

                    required = false) MultipartFile file,

            @RequestParam(value = "linkUrl",

                    required = false) String linkUrl,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        try {



            assignmentService.addAttachment(

                    assignmentId,

                    user.getUserId(),

                    file,

                    linkUrl);



        } catch (RuntimeException e) {



            return "redirect:/classroom/classwork?id="

                    + assignmentId

                    + "&error=attachmentFailed";

        }



        return "redirect:/classroom/classwork?id="

                + assignmentId

                + "&updated=1";

    }





    @PostMapping("/attachment/delete")

    public String removeAttachment(

            @RequestParam("attachmentId") Long attachmentId,

            @RequestParam("assignmentId") Long assignmentId,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        try {



            assignmentService.removeAttachment(

                    attachmentId,

                    user.getUserId());



        } catch (RuntimeException e) {



            return "redirect:/classroom/classwork?id="

                    + assignmentId

                    + "&error=attachmentFailed";

        }



        return "redirect:/classroom/classwork?id="

                + assignmentId

                + "&updated=1";

    }




    @GetMapping("/attachment/download")

    public void downloadAttachment(

            @RequestParam("attachmentId") Long attachmentId,

            HttpSession session,

            HttpServletResponse response)

            throws IOException {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {



            response.sendRedirect(

                    session.getServletContext()

                            .getContextPath()

                            + "/login");



            return;

        }



        try {



            AssignmentService.AttachmentDownload info =

                    assignmentService.resolveAttachment(

                            attachmentId,

                            user.getUserId());



            Path dir =

                    classworkStorageDir()

                            .toAbsolutePath()

                            .normalize();



            Path target =

                    dir.resolve(info.storedName())

                            .normalize();



            if (!target.startsWith(dir)

                    || !Files.isRegularFile(target)) {



                response.sendError(

                        HttpServletResponse.SC_NOT_FOUND);



                return;

            }



            if (!target.toRealPath()

                    .startsWith(dir.toRealPath())) {



                response.sendError(

                        HttpServletResponse.SC_FORBIDDEN);



                return;

            }



            String safeName =

                    org.springframework.util.StringUtils.cleanPath(

                            info.originalName() == null

                                    ? "attachment"

                                    : info.originalName());



            if (safeName.contains("..")) {

                safeName = "attachment";

            }


            safeName = safeName
                    .replace("\"", "_")
                    .replace("\r", "_")
                    .replace("\n", "_");


            response.setContentType(

                    "application/octet-stream");



            response.setHeader(

                    "Content-Disposition",

                    "attachment; filename=\""

                            + safeName + "\"");



            Files.copy(

                    target,

                    response.getOutputStream());



            response.flushBuffer();



        } catch (SecurityException e) {



            response.sendError(

                    HttpServletResponse.SC_FORBIDDEN);



        } catch (IllegalArgumentException e) {



            response.sendError(

                    HttpServletResponse.SC_NOT_FOUND);

        }

    }



    // ==========================================

    // RUBRIC

    // ==========================================



    @PostMapping("/rubric")

    public String saveRubric(

            @RequestParam("assignmentId") Long assignmentId,

            @RequestParam(value = "rubricTitle",

                    required = false) String rubricTitle,

            @RequestParam(value = "rubricCriteriaText",

                    required = false) String criteria,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        try {



            assignmentService.saveRubric(

                    assignmentId,

                    rubricTitle,

                    criteria,

                    user.getUserId());



        } catch (RuntimeException e) {



            return "redirect:/classroom/classwork?id="

                    + assignmentId

                    + "&error=rubricFailed";

        }



        return "redirect:/classroom/classwork?id="

                + assignmentId

                + "&updated=1";

    }



    // ==========================================

    // ADD COMMENT

    // ==========================================



    @PostMapping("/comment")

    public String addComment(

            @RequestParam("assignmentId") Long assignmentId,

            @RequestParam("content") String content,

            @RequestParam(value = "privateComment",

                    defaultValue = "false") boolean privateComment,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        // Private comments are deferred for now

        if (privateComment) {



            return "redirect:/classroom/classwork?id="

                    + assignmentId

                    + "&error=commentFailed";

        }



        try {



            commentService.addComment(

                    assignmentId,

                    user.getUserId(),

                    content,

                    false);



        } catch (RuntimeException e) {



            return "redirect:/classroom/classwork?id="

                    + assignmentId

                    + "&error=commentFailed";

        }



        return "redirect:/classroom/classwork?id="

                + assignmentId

                + "#comments";

    }



    // ==========================================

    // DELETE COMMENT

    // ==========================================



    @PostMapping("/comment/delete")

    public String deleteComment(

            @RequestParam("commentId") Long commentId,

            @RequestParam("assignmentId") Long assignmentId,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        try {



            commentService.deleteComment(

                    commentId,

                    user.getUserId());



        } catch (RuntimeException e) {



            return "redirect:/classroom/classwork?id="

                    + assignmentId

                    + "&error=commentFailed";

        }



        return "redirect:/classroom/classwork?id="

                + assignmentId

                + "#comments";

    }



    // ==========================================

    // REUSABLE CLASSWORK

    // ==========================================



    @GetMapping("/reusable")

    @ResponseBody

    public List<AssignmentDTO> reusable(

            @RequestParam("classroomId") Long classroomId,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return List.of();

        }



        List<AssignmentDTO> result =

                new ArrayList<>();



        for (ClassroomDTO cls :

                classroomService.getClassesForUser(

                        user.getUserId())) {



            if (cls.getTeacher() == null

                    || !Objects.equals(

                            cls.getTeacher().getUserId(),

                            user.getUserId())) {



                continue;

            }



            try {



                for (AssignmentDTO dto :

                        assignmentService.listByClassroom(

                                cls.getClassroomId(),

                                user.getUserId())) {



                    if (!Objects.equals(

                            cls.getClassroomId(),

                            classroomId)) {



                        result.add(dto);

                    }

                }



            } catch (RuntimeException ignored) {

                // Skip unavailable classrooms

            }

        }



        return result;

    }




    @PostMapping("/reuse")

    public String reuse(

            @RequestParam("sourceAssignmentId")

                    Long sourceAssignmentId,

            @RequestParam("classroomId")

                    Long classroomId,

            @RequestParam(value = "status",

                    defaultValue = "DRAFT") String status,

            HttpSession session) {



        UserDTO user = getLoggedInUser(session);



        if (user == null) {

            return "redirect:/login";

        }



        try {



            assignmentService.reuseClasswork(

                    sourceAssignmentId,

                    classroomId,

                    user.getUserId(),

                    status);



        } catch (RuntimeException e) {



            return "redirect:/classroom/dashboard"

                    + "?page=classroom&id="

                    + classroomId

                    + "&tab=classwork"

                    + "&error=reuseFailed";

        }



        return "redirect:/classroom/dashboard"

                + "?page=classroom&id="

                + classroomId

                + "&tab=classwork&materialUpdated=1";

    }



    // ==========================================

    // FILE STORAGE

    // ==========================================



    private Path classworkStorageDir() {



        String configured =

                System.getProperty(

                        "gc.classwork.upload.dir");



        if (configured != null

                && !configured.isBlank()) {



            return Paths.get(configured);

        }



        return Paths.get(

                System.getProperty("user.home"),

                ".googleclassroom",

                "uploads",

                "classwork");

    }



    // ==========================================

    // LOGIN SESSION

    // ==========================================



    private UserDTO getLoggedInUser(

            HttpSession session) {



        Object value =

                session.getAttribute("loggedInUser");



        if (value instanceof UserDTO) {

            return (UserDTO) value;

        }



        if (value != null) {

            session.invalidate();

        }



        return null;

    }

}












