package com.spring.service;



import java.io.IOException;

import java.io.InputStream;

import java.nio.file.Files;

import java.nio.file.Path;

import java.nio.file.Paths;

import java.nio.file.StandardCopyOption;

import java.sql.Timestamp;

import java.util.List;

import java.util.Locale;

import java.util.Objects;

import java.util.Set;

import java.util.UUID;

import java.util.stream.Collectors;



import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.StringUtils;

import org.springframework.web.multipart.MultipartFile;



import com.spring.dto.SubmissionDTO;

import com.spring.entity.Assignment;

import com.spring.entity.AssignmentSubmission;

import com.spring.entity.Classroom;

import com.spring.entity.User;

import com.spring.repository.AssignmentRecipientRepository;

import com.spring.repository.AssignmentRepository;

import com.spring.repository.AssignmentSubmissionRepository;

import com.spring.repository.ClassroomRepository;

import com.spring.repository.UserRepository;

import com.spring.util.HtmlUtil;



import lombok.RequiredArgsConstructor;



@Service

@RequiredArgsConstructor

@Transactional

public class SubmissionServiceImpl implements SubmissionService {



    private static final long MAX_FILE_SIZE = 25L * 1024L * 1024L;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(

            "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx",

            "txt", "csv", "jpg", "jpeg", "png", "gif", "webp", "zip");



    private final AssignmentRepository assignmentRepository;

    private final AssignmentSubmissionRepository submissionRepository;

    private final ClassroomRepository classroomRepository;

    private final UserRepository userRepository;

    private final AssignmentRecipientRepository recipientRepository;

    private final NotificationService notificationService;



    private Path storageDir() {

        String configured = System.getProperty("gc.submission.upload.dir");

        if (configured != null && !configured.isBlank()) {

            return Paths.get(configured);

        }

        return Paths.get(System.getProperty("user.home"),

                ".googleclassroom", "uploads", "submissions");

    }



    @Override

    public SubmissionDTO turnIn(Long assignmentId, Long studentId, MultipartFile file,

                                String textAnswer, String linkUrl) {

        Assignment a = assignmentRepository.findById(assignmentId);

        if (a == null) {

            throw new IllegalArgumentException("Assignment not found");

        }

        if (a.isQuiz() || a.isQuestion()) {

            throw new IllegalArgumentException("Use the quiz/question form to answer this classwork");

        }

        Classroom c = a.getClassroom();

        if (c == null) {

            throw new IllegalArgumentException("Classroom not found");

        }

        if (c.isArchived()) {

            throw new IllegalStateException("This classroom is archived");

        }

        if (!a.isAcceptingSubmissions()) {
            throw new IllegalStateException("Submissions are closed");
        }
        if (!a.isPublished()) {

            throw new SecurityException("This assignment is not published");

        }

        if (!classroomRepository.isMember(c.getClassroomId(), studentId)) {

            throw new SecurityException("Not enrolled in this classroom");

        }

        if (!recipientRepository.findStudentIdsByAssignmentId(assignmentId).isEmpty()

                && !recipientRepository.exists(assignmentId, studentId)) {

            throw new SecurityException("This assignment is not assigned to you");

        }

        if (a.getDueDate() != null && a.getDueDate().before(new Timestamp(System.currentTimeMillis()))

                && Boolean.FALSE.equals(a.getAllowLate())) {

            throw new IllegalArgumentException("Late submissions are not allowed");

        }



        String cleanedText = null;

        if (textAnswer != null && !textAnswer.isBlank()) {

            cleanedText = HtmlUtil.sanitizeRichText(textAnswer, 20000);

        }

        String validLink = HtmlUtil.validateHttpLink(linkUrl);





        User student = userRepository.findById(studentId);

        if (student == null) {

            throw new IllegalArgumentException("User not found");

        }



        AssignmentSubmission sub = submissionRepository.findByAssignmentAndStudent(assignmentId, studentId);

        if (sub == null) {

            sub = new AssignmentSubmission();

            sub.setAssignment(a);

            sub.setStudent(student);

        } else if (AssignmentSubmission.STATUS_TURNED_IN.equalsIgnoreCase(sub.getStatus())) {

            throw new IllegalStateException("You already turned this in. Unsubmit first to resubmit.");

        }



        String stored = null;

        String original = null;

        String contentType = null;

        if (file != null && !file.isEmpty()) {

            stored = storeFile(file);

            original = StringUtils.cleanPath(file.getOriginalFilename() == null

                    ? "submission" : file.getOriginalFilename());

            if (original.length() > 255) {

                original = original.substring(0, 255);

            }

            contentType = file.getContentType();

            if (sub.getFilePath() != null) {

                deleteStored(sub.getFilePath());

            }

        }



        if (stored != null) {

            sub.setFilePath(stored);

            sub.setOriginalName(original);

            sub.setContentType(contentType);

        }

        sub.setTextAnswer(cleanedText);

        sub.setLinkUrl(validLink);

        sub.setStatus(AssignmentSubmission.STATUS_TURNED_IN);

        sub.setSubmittedAt(new Timestamp(System.currentTimeMillis()));

        sub.setUpdatedAt(sub.getSubmittedAt());

        sub.setReturnedAt(null);

        sub.setGrade(null);

        sub.setFeedback(null);

        submissionRepository.save(sub);



        notificationService.notifyUser(c.getTeacher() == null ? null : c.getTeacher().getUserId(),

                c.getClassroomId(), "SUBMISSION", "New submission",

                student.getFullName() + " turned in " + a.getTitle(),

                "/classroom/classwork?id=" + assignmentId,

                "submission:" + sub.getSubmissionId() + ":turnedin:"

                        + sub.getSubmittedAt().getTime());

        return toDto(sub);

    }



    @Override

    public void unsubmit(Long assignmentId, Long studentId) {

        AssignmentSubmission sub = submissionRepository.findByAssignmentAndStudent(assignmentId, studentId);

        if (sub == null) {

            return;

        }

        if (AssignmentSubmission.STATUS_RETURNED.equalsIgnoreCase(sub.getStatus())

                || sub.getGrade() != null) {

            throw new SecurityException("Returned or graded work cannot be unsubmitted");

        }

        if (sub.getFilePath() != null) {

            deleteStored(sub.getFilePath());

        }

        sub.setFilePath(null);

        sub.setOriginalName(null);

        sub.setContentType(null);

        sub.setTextAnswer(null);

        sub.setLinkUrl(null);

        sub.setSubmittedAt(null);

        sub.setStatus(AssignmentSubmission.STATUS_ASSIGNED);

        sub.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        submissionRepository.save(sub);

    }



    @Override

    public void gradeSubmission(Long submissionId, Long teacherId, Integer grade, String feedback) {

        AssignmentSubmission sub = submissionRepository.findById(submissionId);

        if (sub == null) {

            throw new IllegalArgumentException("Submission not found");

        }

        Assignment a = sub.getAssignment();

        Classroom c = a == null ? null : a.getClassroom();

        if (c == null || c.getTeacher() == null || !Objects.equals(c.getTeacher().getUserId(), teacherId)) {

            throw new SecurityException("Only the classroom teacher can grade");

        }

        if (c.isArchived() || !a.isPublished() || !a.isGraded() && grade != null) {
            throw new IllegalStateException("Grading is not available for this work");
        }
        if (!sub.isTurnedIn()) {
            throw new IllegalStateException("Student has not turned in this work");
        }
        if (a.getMaxPoints() != null && grade == null) {
            throw new IllegalArgumentException("Enter a grade first");
        }

        if (grade != null) {

            if (grade < 0) {

                throw new IllegalArgumentException("Grade cannot be negative");

            }

            if (a.getMaxPoints() != null && grade > a.getMaxPoints()) {

                throw new IllegalArgumentException("Grade cannot exceed the maximum points");

            }

        }

        sub.setGrade(grade);

        sub.setFeedback(feedback == null ? null : HtmlUtil.sanitizeRichText(feedback, 5000));

        sub.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        submissionRepository.save(sub);

    }



    @Override

    public void returnWork(Long submissionId, Long teacherId, Integer grade, String feedback) {

        gradeSubmission(submissionId, teacherId, grade, feedback);

        AssignmentSubmission sub = submissionRepository.findById(submissionId);

        sub.setStatus(AssignmentSubmission.STATUS_RETURNED);

        sub.setReturnedAt(new Timestamp(System.currentTimeMillis()));

        submissionRepository.save(sub);

        Assignment a = sub.getAssignment();

        notificationService.notifyUser(sub.getStudent().getUserId(),

                a.getClassroom().getClassroomId(), "GRADE", "Work returned",

                a.getTitle() + " was returned" + (grade == null ? "" : " with a grade of " + grade),

                "/classroom/classwork?id=" + a.getAssignmentId(),

                "submission:" + sub.getSubmissionId() + ":returned:" + sub.getReturnedAt().getTime());

    }



    @Override

    @Transactional(readOnly = true)

    public SubmissionDTO mySubmission(Long assignmentId, Long studentId) {

        AssignmentSubmission s = submissionRepository.findByAssignmentAndStudent(assignmentId, studentId);

        return s == null ? null : toStudentDto(s);

    }



    @Override

    @Transactional(readOnly = true)

    public List<SubmissionDTO> listForAssignment(Long assignmentId, Long teacherId) {

        Assignment a = assignmentRepository.findById(assignmentId);

        if (a == null) {

            throw new IllegalArgumentException("Assignment not found");

        }

        Classroom c = a.getClassroom();

        if (c == null || c.getTeacher() == null || !c.getTeacher().getUserId().equals(teacherId)) {

            throw new SecurityException("Only teacher");

        }

        return submissionRepository.findByAssignmentId(assignmentId).stream()

                .map(this::toDto).collect(Collectors.toList());

    }



    @Override

    @Transactional(readOnly = true)

    public List<SubmissionDTO> listForStudent(Long studentId) {

        return submissionRepository.findByStudentId(studentId).stream()

                .map(this::toStudentDto).collect(Collectors.toList());

    }



    @Override

    @Transactional(readOnly = true)

    public SubmissionDTO getById(Long submissionId, Long requesterId) {

        AssignmentSubmission s = submissionRepository.findById(submissionId);

        if (s == null) {

            throw new IllegalArgumentException("Submission not found");

        }

        Assignment a = s.getAssignment();

        Classroom c = a.getClassroom();

        boolean teacher = c.getTeacher() != null && Objects.equals(c.getTeacher().getUserId(), requesterId);

        boolean owner = s.getStudent() != null && Objects.equals(s.getStudent().getUserId(), requesterId);

        if (!teacher && !owner) {

            throw new SecurityException("Not allowed");

        }

        return teacher ? toDto(s) : toStudentDto(s);

    }



    private SubmissionDTO toStudentDto(AssignmentSubmission s) {
        SubmissionDTO dto = toDto(s);
        if (!dto.isReturned()) {
            dto.setGrade(null);
            dto.setFeedback(null);
        }
        return dto;
    }

    private SubmissionDTO toDto(AssignmentSubmission s) {

        SubmissionDTO d = new SubmissionDTO();

        d.setSubmissionId(s.getSubmissionId());

        Assignment a = s.getAssignment();

        d.setAssignmentId(a == null ? null : a.getAssignmentId());

        d.setStudentId(s.getStudent() == null ? null : s.getStudent().getUserId());

        d.setStudentName(s.getStudent() == null ? null : s.getStudent().getFullName());

        d.setOriginalName(s.getOriginalName());

        d.setTextAnswer(s.getTextAnswer());

        d.setLinkUrl(s.getLinkUrl());

        d.setStatus(s.getStatus());

        d.setSubmittedAt(s.getSubmittedAt());

        d.setReturnedAt(s.getReturnedAt());

        d.setGrade(s.getGrade());
        d.setCanUnsubmit(AssignmentSubmission.STATUS_TURNED_IN.equalsIgnoreCase(s.getStatus())
                && s.getGrade() == null);
        d.setMaxPoints(a == null ? null : a.getMaxPoints());

        d.setFeedback(s.getFeedback());

        d.setLate(a != null && a.getDueDate() != null && s.getSubmittedAt() != null

                && s.getSubmittedAt().after(a.getDueDate()));

        return d;

    }



    private String storeFile(MultipartFile file) {

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new IllegalArgumentException("File too large (max 25MB)");

        }

        String original = StringUtils.cleanPath(file.getOriginalFilename() == null

                ? "submission" : file.getOriginalFilename());

        if (original.contains("..")) {

            throw new IllegalArgumentException("Invalid filename");

        }

        int idx = original.lastIndexOf('.');

        String ext = idx < 0 ? "" : original.substring(idx + 1).toLowerCase(Locale.ROOT);

        if (ext.isEmpty() || !ALLOWED_EXTENSIONS.contains(ext)) {

            throw new IllegalArgumentException("File type not allowed");

        }

        String stored = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        Path dir = storageDir();

        try {

            Files.createDirectories(dir);

            Path target = dir.resolve(stored).normalize();

            if (!target.startsWith(dir.normalize())) {

                throw new IllegalArgumentException("Invalid path");

            }

            try (InputStream in = file.getInputStream()) {

                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);

            }

        } catch (IOException e) {

            throw new IllegalStateException("Upload failed");

        }

        return stored;

    }



    private void deleteStored(String storedName) {

        try {

            Path dir = storageDir().normalize();

            Path p = dir.resolve(storedName).normalize();

            if (p.startsWith(dir)) {

                Files.deleteIfExists(p);

            }

        } catch (IOException ignored) {

            // best effort

        }

    }



    @Override

    @Transactional(readOnly = true)

    public SubmissionDownload resolveDownload(Long submissionId, Long requesterId) {

        AssignmentSubmission s = submissionRepository.findById(submissionId);

        if (s == null || s.getFilePath() == null || s.getFilePath().isBlank()) {

            throw new IllegalArgumentException("Not found");

        }

        Assignment a = s.getAssignment();

        if (a == null || a.getClassroom() == null) {

            throw new IllegalArgumentException("Invalid");

        }

        Classroom c = a.getClassroom();

        boolean teacher = c.getTeacher() != null && c.getTeacher().getUserId().equals(requesterId);

        boolean owner = s.getStudent() != null && s.getStudent().getUserId().equals(requesterId);

        boolean member = classroomRepository.isMember(c.getClassroomId(), requesterId);

        if (!teacher && !(owner && member)) {

            throw new SecurityException("Not allowed");

        }

        return new SubmissionDownload(s.getFilePath(),

                s.getOriginalName() == null ? "submission" : s.getOriginalName(),

                c.getClassroomId());

    }

}












