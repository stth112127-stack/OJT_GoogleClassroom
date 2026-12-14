package com.spring.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.spring.dto.AssignmentAttachmentDTO;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.ClassworkForm;
import com.spring.dto.QuestionOptionDTO;
import com.spring.dto.QuizOptionDTO;
import com.spring.dto.QuizQuestionDTO;
import com.spring.dto.RubricCriterionDTO;
import com.spring.dto.RubricDTO;
import com.spring.entity.Assignment;
import com.spring.entity.AssignmentAttachment;
import com.spring.entity.AssignmentRecipient;
import com.spring.entity.AssignmentSubmission;
import com.spring.entity.Classroom;
import com.spring.entity.QuestionOption;
import com.spring.entity.QuizOption;
import com.spring.entity.QuizQuestion;
import com.spring.entity.Rubric;
import com.spring.entity.RubricCriterion;
import com.spring.entity.Topic;
import com.spring.entity.User;
import com.spring.repository.AssignmentAttachmentRepository;
import com.spring.repository.AssignmentRecipientRepository;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.AssignmentSubmissionRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.ClassworkCommentRepository;
import com.spring.repository.QuestionOptionRepository;
import com.spring.repository.QuestionResponseRepository;
import com.spring.repository.QuizAnswerRepository;
import com.spring.repository.QuizAttemptRepository;
import com.spring.repository.QuizOptionRepository;
import com.spring.repository.QuizQuestionRepository;
import com.spring.repository.RubricCriterionRepository;
import com.spring.repository.RubricRepository;
import com.spring.repository.RubricScoreRepository;
import com.spring.repository.TopicRepository;
import com.spring.repository.UserRepository;
import com.spring.util.HtmlUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignmentServiceImpl implements AssignmentService {

    private static final long MAX_FILE_SIZE = 25L * 1024L * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx",
            "txt", "csv", "jpg", "jpeg", "png", "gif", "webp", "zip");
    private static final Set<String> ALLOWED_CONTENT_PREFIXES = Set.of(
            "application/", "image/", "text/");

    private final AssignmentRepository assignmentRepository;
    private final ClassroomRepository classroomRepository;
    private final UserRepository userRepository;
    private final TopicRepository topicRepository;
    private final AssignmentAttachmentRepository attachmentRepository;
    private final AssignmentRecipientRepository recipientRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final ClassworkCommentRepository commentRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final QuestionResponseRepository questionResponseRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizOptionRepository quizOptionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final RubricRepository rubricRepository;
    private final RubricCriterionRepository rubricCriterionRepository;
    private final RubricScoreRepository rubricScoreRepository;
    private final NotificationService notificationService;

    // ------------------------------------------------------------------
    // Permissions
    // ------------------------------------------------------------------

    private Classroom getClassroom(Long classroomId) {
        if (classroomId == null) {
            throw new IllegalArgumentException("Classroom is required");
        }
        Classroom c = classroomRepository.findById(classroomId);
        if (c == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        return c;
    }

    private boolean isTeacher(Classroom c, Long userId) {
        return c != null && c.getTeacher() != null
                && Objects.equals(c.getTeacher().getUserId(), userId);
    }

    private Classroom assertTeacherClassroom(Long classroomId, Long teacherId) {
        Classroom c = getClassroom(classroomId);
        if (!isTeacher(c, teacherId)) {
            throw new SecurityException("Only the classroom teacher can do this");
        }
        return c;
    }

    private void assertCanView(Classroom c, Long userId) {
        if (isTeacher(c, userId)) {
            return;
        }
        if (!classroomRepository.isMember(c.getClassroomId(), userId)) {
            throw new SecurityException("You cannot access this classroom");
        }
    }

    // ------------------------------------------------------------------
    // Create / update
    // ------------------------------------------------------------------

    @Override
    public Long createClasswork(ClassworkForm form, Long teacherId, List<MultipartFile> files) {
        if (form == null) {
            throw new IllegalArgumentException("Missing classwork data");
        }
        Classroom classroom = assertTeacherClassroom(form.getClassroomId(), teacherId);
        if (classroom.isArchived()) {
            throw new IllegalStateException("This classroom is archived");
        }
        Assignment a = new Assignment();
        a.setClassroom(classroom);
        applyCommon(a, form, classroom);

        String type = a.getClassworkType();
        if (Assignment.TYPE_QUESTION.equals(type)) {
            String question = form.getQuestionText();
            if (question == null || question.trim().isEmpty()) {
                throw new IllegalArgumentException("Question text is required");
            }
            a.setDescription(HtmlUtil.sanitizeRichText(question, 5000));
            a.setMaxPoints(form.getMaxPoints());
        }

        assignmentRepository.save(a);

        if (Assignment.TYPE_QUESTION.equals(type)) {
            saveQuestionOptions(a, form.getQuestionOptionsText());
        }

        replaceRecipients(a, classroom, form.getRecipientIds());
        saveLinkAttachments(a, form.getLinkUrls());
        saveFileAttachments(a, files);
        if (form.getRubricCriteriaText() != null && !form.getRubricCriteriaText().isBlank()) {
            saveRubric(a.getAssignmentId(), form.getRubricTitle(), form.getRubricCriteriaText(), teacherId);
        }

        if (a.isPublished()) {
            notifyPublished(a, classroom);
        }
        return a.getAssignmentId();
    }

    @Override
    public Long createAssignment(Long classroomId, Long teacherId, String title, String description,
                                 String topic, Timestamp dueDate, Integer maxPoints) {
        ClassworkForm form = new ClassworkForm();
        form.setClassroomId(classroomId);
        form.setClassworkType(Assignment.TYPE_ASSIGNMENT);
        form.setTitle(title);
        form.setDescription(description);
        form.setTopicName(topic);
        form.setDueDate(dueDate == null ? null : dueDate.toString());
        form.setMaxPoints(maxPoints);
        form.setStatus(Assignment.STATUS_PUBLISHED);
        return createClasswork(form, teacherId, List.of());
    }

    @Override
    public void updateClasswork(Long assignmentId, ClassworkForm form, Long teacherId) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null) {
            throw new IllegalArgumentException("Classwork not found");
        }
        Classroom classroom = assertTeacherClassroom(a.getClassroom().getClassroomId(), teacherId);
        if (classroom.isArchived()) {
            throw new IllegalStateException("This classroom is archived");
        }
        Timestamp previousDue = a.getDueDate();
        boolean previouslyPublished = a.isPublished();
        applyCommon(a, form, classroom);

        if (Assignment.TYPE_QUESTION.equals(a.getClassworkType())) {
            if (form.getQuestionText() != null && !form.getQuestionText().isBlank()) {
                a.setDescription(HtmlUtil.sanitizeRichText(form.getQuestionText(), 5000));
            }
            a.setMaxPoints(form.getMaxPoints());
            if (form.getQuestionOptionsText() != null) {
                saveQuestionOptions(a, form.getQuestionOptionsText());
            }
        }

        assignmentRepository.save(a);
        replaceRecipients(a, classroom, form.getRecipientIds());
        if (form.getRubricCriteriaText() != null && !form.getRubricCriteriaText().isBlank()) {
            saveRubric(assignmentId, form.getRubricTitle(), form.getRubricCriteriaText(), teacherId);
        }
        if (a.isPublished()) {
            notifyPublished(a, classroom);
            if (previouslyPublished && !Objects.equals(previousDue, a.getDueDate())) {
                notifyAssigned(a, classroom, "DUE_DATE_UPDATED", "Due date changed", "The due date for " + a.getTitle() + " has changed.", null);
            }
        }
    }

    @Override
    public void setAcceptingSubmissions(Long id, Long teacherId, boolean enabled) {
        Assignment a = assignmentRepository.findById(id);
        if (a == null) throw new IllegalArgumentException("Assignment not found");
        Classroom c = assertTeacherClassroom(a.getClassroom().getClassroomId(), teacherId);
        if (c.isArchived() || a.isQuiz() || a.isQuestion()) throw new IllegalStateException("Not available");
        a.setAcceptingSubmissions(enabled);
        assignmentRepository.save(a);
    }

    private void applyCommon(Assignment a, ClassworkForm form, Classroom classroom) {
        String title = form.getTitle() == null ? "" : form.getTitle().trim();
        if (title.isEmpty() || title.length() > 200) {
            throw new IllegalArgumentException("Title is required and must be at most 200 characters");
        }
        a.setTitle(title);
        a.setDescription(HtmlUtil.sanitizeRichText(form.getDescription(), 5000));

        String type = form.getClassworkType() == null ? Assignment.TYPE_ASSIGNMENT
                : form.getClassworkType().trim().toUpperCase(Locale.ROOT);
        if (!Assignment.TYPE_ASSIGNMENT.equals(type)
                && !Assignment.TYPE_QUIZ.equals(type)
                && !Assignment.TYPE_QUESTION.equals(type)) {
            throw new IllegalArgumentException("Unknown classwork type");
        }
        a.setClassworkType(type);

        String status = form.getStatus() == null ? Assignment.STATUS_PUBLISHED
                : form.getStatus().trim().toUpperCase(Locale.ROOT);
        if (!Assignment.STATUS_DRAFT.equals(status)
                && !Assignment.STATUS_SCHEDULED.equals(status)
                && !Assignment.STATUS_PUBLISHED.equals(status)) {
            throw new IllegalArgumentException("Unknown status");
        }
        if (Assignment.STATUS_SCHEDULED.equals(status)) {
            Timestamp scheduled = parseTimestamp(form.getScheduledAt());
            if (scheduled == null) {
                throw new IllegalArgumentException("Scheduled posts need a date and time");
            }
            if (scheduled.before(new Timestamp(System.currentTimeMillis()))) {
                throw new IllegalArgumentException("Scheduled date must be in the future");
            }
            a.setScheduledAt(scheduled);
            a.setPublishedAt(null);
        } else if (Assignment.STATUS_PUBLISHED.equals(status)) {
            if (a.getPublishedAt() == null) {
                a.setPublishedAt(new Timestamp(System.currentTimeMillis()));
            }
            a.setScheduledAt(null);
        }
        a.setStatus(status);

        a.setDueDate(parseTimestamp(form.getDueDate()));
        Integer points = form.getMaxPoints();

        if (points != null && (points < 0 || points > 100)) {
            throw new IllegalArgumentException(
                "Points must be between 0 and 100."
            );
        }
        a.setMaxPoints(form.getMaxPoints());

        a.setAllowLate(form.isAllowLate());
        a.setAllowEditAnswers(form.isAllowEditAnswers());
        a.setAllowPeerReply(form.isAllowPeerReply());
        a.setShowClassSummary(form.isShowClassSummary());

        applyTopic(a, classroom, form.getTopicId(), form.getTopicName());
    }

    private void applyTopic(Assignment a, Classroom classroom, Long topicId, String topicName) {
        Long classroomId = classroom.getClassroomId();
        if (topicId != null) {
            Topic t = topicRepository.findById(topicId);
            if (t == null || !Objects.equals(t.getClassroom().getClassroomId(), classroomId)) {
                throw new IllegalArgumentException("Topic does not belong to this classroom");
            }
            a.setTopicId(t.getTopicId());
            a.setTopic(t.getTopicName());
            return;
        }
        String name = topicName == null ? null : topicName.trim();
        if (name == null || name.isEmpty()) {
            a.setTopicId(null);
            a.setTopic(null);
            return;
        }
        if (name.length() > 120) {
            throw new IllegalArgumentException("Topic name too long");
        }
        Topic existing = topicRepository.findByClassroomId(classroomId).stream()
                .filter(t -> t.getTopicName() != null && t.getTopicName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
        if (existing == null) {
            Topic t = new Topic();
            t.setClassroom(classroom);
            t.setTopicName(name);
            topicRepository.save(t);
            existing = t;
        }
        a.setTopicId(existing.getTopicId());
        a.setTopic(existing.getTopicName());
    }

    private void replaceRecipients(Assignment a, Classroom classroom, List<Long> requested) {
        recipientRepository.deleteByAssignmentId(a.getAssignmentId());
        if (requested == null || requested.isEmpty()) {
            return;
        }
        Set<Long> unique = new HashSet<>(requested);
        for (Long studentId : unique) {
            if (studentId == null || !classroomRepository.isMember(classroom.getClassroomId(), studentId)) {
                throw new SecurityException("Recipient is not a member of this classroom");
            }
            User student = userRepository.findById(studentId);
            if (student == null) {
                throw new IllegalArgumentException("Student not found");
            }
            AssignmentRecipient r = new AssignmentRecipient();
            r.setAssignment(a);
            r.setStudent(student);
            recipientRepository.save(r);
        }
    }

    private void saveQuestionOptions(Assignment a, String optionsText) {
        questionOptionRepository.deleteByAssignmentId(a.getAssignmentId());
        if (optionsText == null) {
            return;
        }
        int position = 0;
        for (String line : optionsText.split("\\r?\\n")) {
            String text = line.trim();
            if (text.isEmpty()) {
                continue;
            }
            if (text.length() > 500) {
                throw new IllegalArgumentException("Option is too long");
            }
            QuestionOption option = new QuestionOption();
            option.setAssignment(a);
            option.setOptionText(text);
            option.setPosition(position++);
            questionOptionRepository.save(option);
        }
    }

    // ------------------------------------------------------------------
    // Attachments
    // ------------------------------------------------------------------

    private void saveLinkAttachments(Assignment a, List<String> links) {
        if (links == null) {
            return;
        }
        for (String link : links) {
            String valid = HtmlUtil.validateHttpLink(link);
            if (valid == null) {
                continue;
            }
            AssignmentAttachment att = new AssignmentAttachment();
            att.setAssignment(a);
            att.setLinkUrl(valid);
            attachmentRepository.save(att);
        }
    }

    private void saveFileAttachments(Assignment a, List<MultipartFile> files) {
        if (files == null) {
            return;
        }
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            storeFile(a, file);
        }
    }

    @Override
    public void addAttachment(Long assignmentId, Long teacherId, MultipartFile file, String linkUrl) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null) {
            throw new IllegalArgumentException("Classwork not found");
        }
        assertTeacherClassroom(a.getClassroom().getClassroomId(), teacherId);
        if (file != null && !file.isEmpty()) {
            storeFile(a, file);
            return;
        }
        String valid = HtmlUtil.validateHttpLink(linkUrl);
        if (valid == null) {
            throw new IllegalArgumentException("Choose a file or enter a link");
        }
        AssignmentAttachment att = new AssignmentAttachment();
        att.setAssignment(a);
        att.setLinkUrl(valid);
        attachmentRepository.save(att);
    }

    private void storeFile(Assignment a, MultipartFile file) {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File too large (max 25MB)");
        }
        String original = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename());
        if (original.contains("..")) {
            throw new IllegalArgumentException("Invalid filename");
        }
        String ext = extension(original);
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
        Path dir = storageDir();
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
        AssignmentAttachment att = new AssignmentAttachment();
        att.setAssignment(a);
        att.setStoredName(stored);
        att.setOriginalName(original.length() > 255 ? original.substring(0, 255) : original);
        att.setContentType(contentType != null && contentType.length() > 150
                ? contentType.substring(0, 150) : contentType);
        att.setFileSize(file.getSize());
        attachmentRepository.save(att);
    }

    @Override
    public void removeAttachment(Long attachmentId, Long teacherId) {
        AssignmentAttachment att = attachmentRepository.findById(attachmentId);
        if (att == null) {
            return;
        }
        assertTeacherClassroom(att.getAssignment().getClassroom().getClassroomId(), teacherId);
        deleteStoredFile(att.getStoredName());
        attachmentRepository.delete(att);
    }

    @Override
    @Transactional(readOnly = true)
    public AttachmentDownload resolveAttachment(Long attachmentId, Long requesterId) {
        AssignmentAttachment att = attachmentRepository.findById(attachmentId);
        if (att == null || att.getAssignment() == null) {
            throw new IllegalArgumentException("Attachment not found");
        }
        Assignment a = att.getAssignment();
        Classroom c = a.getClassroom();
        assertCanView(c, requesterId);
        if (!isTeacher(c, requesterId)) {
            if (!a.isPublished()) {
                throw new SecurityException("Not available");
            }
            if (!recipientRepository.findStudentIdsByAssignmentId(a.getAssignmentId()).isEmpty()
                    && !recipientRepository.exists(a.getAssignmentId(), requesterId)) {
                throw new SecurityException("Not assigned to you");
            }
        }
        if (att.getStoredName() == null) {
            throw new IllegalArgumentException("Attachment has no file");
        }
        return new AttachmentDownload(c.getClassroomId(), att.getOriginalName(), att.getStoredName());
    }

    // ------------------------------------------------------------------
    // Listing / reading
    // ------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentDTO> listByClassroom(Long classroomId, Long requesterId) {
        Classroom c = getClassroom(classroomId);
        assertCanView(c, requesterId);
        boolean teacher = isTeacher(c, requesterId);
        List<Assignment> assignments = assignmentRepository.findByClassroomId(classroomId);
        List<Long> ids = assignments.stream().map(Assignment::getAssignmentId).collect(Collectors.toList());
        Map<Long, List<AssignmentRecipient>> recipientsByAssignment = recipientRepository
                .findByAssignmentIds(ids).stream()
                .collect(Collectors.groupingBy(r -> r.getAssignment().getAssignmentId()));
        Map<Long, List<AssignmentAttachment>> attachmentsByAssignment = attachmentRepository
                .findByAssignmentIds(ids).stream()
                .collect(Collectors.groupingBy(x -> x.getAssignment().getAssignmentId()));
        Map<Long, List<AssignmentSubmission>> submissionsByAssignment = submissionRepository
                .findByAssignmentIds(ids).stream()
                .collect(Collectors.groupingBy(x -> x.getAssignment().getAssignmentId()));
        int memberCount = classroomRepository.findMembersByClassroomId(classroomId).size();

        List<AssignmentDTO> result = new ArrayList<>();
        for (Assignment a : assignments) {
            List<AssignmentRecipient> recipients =
                    recipientsByAssignment.getOrDefault(a.getAssignmentId(), List.of());
            if (!teacher) {
                if (!a.isPublished()) {
                    continue;
                }
                if (!recipients.isEmpty() && recipients.stream()
                        .noneMatch(r -> Objects.equals(r.getStudent().getUserId(), requesterId))) {
                    continue;
                }
            }
            AssignmentDTO dto = toDto(a,
                    attachmentsByAssignment.getOrDefault(a.getAssignmentId(), List.of()),
                    recipients,
                    submissionsByAssignment.getOrDefault(a.getAssignmentId(), List.of()),
                    memberCount);
            result.add(dto);
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentDTO getDetail(Long assignmentId, Long requesterId) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null) {
            throw new IllegalArgumentException("Classwork not found");
        }
        Classroom c = a.getClassroom();
        assertCanView(c, requesterId);
        boolean teacher = isTeacher(c, requesterId);
        List<AssignmentRecipient> recipients = recipientRepository.findByAssignmentId(assignmentId);
        if (!teacher) {
            if (!a.isPublished()) {
                throw new SecurityException("Not available yet");
            }
            if (!recipients.isEmpty() && recipients.stream()
                    .noneMatch(r -> Objects.equals(r.getStudent().getUserId(), requesterId))) {
                throw new SecurityException("Not assigned to you");
            }
        }
        List<AssignmentSubmission> submissions = submissionRepository.findByAssignmentId(assignmentId);
        int memberCount = classroomRepository.findMembersByClassroomId(c.getClassroomId()).size();
        AssignmentDTO dto = toDto(a, attachmentRepository.findByAssignmentId(assignmentId),
                recipients, submissions, memberCount);

        if (a.isQuiz()) {
            List<QuizQuestionDTO> questions = new ArrayList<>();
            for (QuizQuestion q : quizQuestionRepository.findByAssignmentId(assignmentId)) {
                QuizQuestionDTO qd = new QuizQuestionDTO();
                qd.setQuestionId(q.getQuestionId());
                qd.setAssignmentId(assignmentId);
                qd.setQuestionText(q.getQuestionText());
                qd.setQuestionType(q.getQuestionType());
                qd.setPoints(q.getPoints());
                qd.setPosition(q.getPosition() == null ? 0 : q.getPosition());
                if (teacher) {
                    qd.setCorrectAnswer(q.getCorrectAnswer());
                }
                for (QuizOption o : quizOptionRepository.findByQuestionId(q.getQuestionId())) {
                    QuizOptionDTO od = new QuizOptionDTO();
                    od.setOptionId(o.getOptionId());
                    od.setOptionText(o.getOptionText());
                    od.setPosition(o.getPosition() == null ? 0 : o.getPosition());
                    if (teacher) {
                        od.setCorrect(Boolean.TRUE.equals(o.getCorrect()));
                    }
                    qd.getOptions().add(od);
                }
                questions.add(qd);
            }
            dto.setQuizQuestions(questions);
        }
        if (a.isQuestion()) {
            List<QuestionOptionDTO> options = new ArrayList<>();
            for (QuestionOption o : questionOptionRepository.findByAssignmentId(assignmentId)) {
                QuestionOptionDTO od = new QuestionOptionDTO();
                od.setOptionId(o.getOptionId());
                od.setOptionText(o.getOptionText());
                od.setPosition(o.getPosition() == null ? 0 : o.getPosition());
                options.add(od);
            }
            dto.setQuestionOptions(options);
        }
        Rubric rubric = rubricRepository.findByAssignmentId(assignmentId);
        if (rubric != null) {
            RubricDTO rd = new RubricDTO();
            rd.setRubricId(rubric.getRubricId());
            rd.setAssignmentId(assignmentId);
            rd.setTitle(rubric.getTitle());
            for (RubricCriterion cr : rubricCriterionRepository.findByRubricId(rubric.getRubricId())) {
                RubricCriterionDTO cd = new RubricCriterionDTO();
                cd.setCriterionId(cr.getCriterionId());
                cd.setRubricId(rubric.getRubricId());
                cd.setTitle(cr.getTitle());
                cd.setDescription(cr.getDescription());
                cd.setMaxPoints(cr.getMaxPoints());
                cd.setPosition(cr.getPosition() == null ? 0 : cr.getPosition());
                rd.getCriteria().add(cd);
            }
            dto.setRubric(rd);
        }
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentDTO> listUpcomingForClassroom(Long classroomId, Long requesterId, int limit) {
        List<AssignmentDTO> all = listByClassroom(classroomId, requesterId);
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return all.stream()
                .filter(a -> a.isPublished())
                .filter(a -> a.getDueDate() != null && !a.getDueDate().before(now))
                .sorted((x, y) -> x.getDueDate().compareTo(y.getDueDate()))
                .limit(limit <= 0 ? 10 : limit)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentDTO> listUpcomingForStudent(Long studentId, int limit) {
        List<Classroom> classrooms = classroomRepository.findClassesByUserId(studentId);
        List<AssignmentDTO> result = new ArrayList<>();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        for (Classroom c : classrooms) {
            if (isTeacher(c, studentId)) {
                continue;
            }
            try {
                result.addAll(listByClassroom(c.getClassroomId(), studentId));
            } catch (RuntimeException ignored) {
                // ignore classrooms the user can no longer access
            }
        }
        return result.stream()
                .filter(a -> a.isPublished())
                .filter(a -> a.getDueDate() != null && !a.getDueDate().before(now))
                .sorted((x, y) -> x.getDueDate().compareTo(y.getDueDate()))
                .limit(limit <= 0 ? 10 : limit)
                .collect(Collectors.toList());
    }

    private AssignmentDTO toDto(Assignment a, List<AssignmentAttachment> attachments,
                                List<AssignmentRecipient> recipients,
                                List<AssignmentSubmission> submissions, int memberCount) {
        AssignmentDTO d = new AssignmentDTO();
        d.setAssignmentId(a.getAssignmentId());
        d.setClassroomId(a.getClassroom() != null ? a.getClassroom().getClassroomId() : null);
        d.setTitle(a.getTitle());
        d.setDescription(a.getDescription());
        d.setTopic(a.getTopic());
        d.setTopicId(a.getTopicId());
        d.setDueDate(a.getDueDate());
        d.setMaxPoints(a.getMaxPoints());
        d.setCreatedAt(a.getCreatedAt());
        d.setClassworkType(a.getClassworkType() == null ? Assignment.TYPE_ASSIGNMENT : a.getClassworkType());
        d.setStatus(a.getStatus() == null ? Assignment.STATUS_PUBLISHED : a.getStatus());
        d.setScheduledAt(a.getScheduledAt());
        d.setPublishedAt(a.getPublishedAt());
        d.setAcceptingSubmissions(a.isAcceptingSubmissions());
        d.setAllowLate(!Boolean.FALSE.equals(a.getAllowLate()));
        d.setAllowEditAnswers(!Boolean.FALSE.equals(a.getAllowEditAnswers()));
        d.setAllowPeerReply(Boolean.TRUE.equals(a.getAllowPeerReply()));
        d.setShowClassSummary(Boolean.TRUE.equals(a.getShowClassSummary()));
        if (a.getClassroom() != null && a.getClassroom().getTeacher() != null) {
            d.setTeacherName(a.getClassroom().getTeacher().getFullName());
        }
        for (AssignmentAttachment att : attachments) {
            AssignmentAttachmentDTO ad = new AssignmentAttachmentDTO();
            ad.setAttachmentId(att.getAttachmentId());
            ad.setAssignmentId(a.getAssignmentId());
            ad.setLinkUrl(att.getLinkUrl());
            ad.setOriginalName(att.getOriginalName());
            ad.setContentType(att.getContentType());
            ad.setFileSize(att.getFileSize());
            d.getAttachments().add(ad);
        }
        for (AssignmentRecipient r : recipients) {
            if (r.getStudent() != null) {
                d.getRecipientIds().add(r.getStudent().getUserId());
                d.getRecipientNames().add(r.getStudent().getFullName());
            }
        }
        int assigned = recipients.isEmpty() ? memberCount : recipients.size();
        int turnedIn = 0;
        int graded = 0;
        int toReview = 0;
        for (AssignmentSubmission s : submissions) {
            if (s.getStudent() == null || !classroomRepository.isMember(a.getClassroom().getClassroomId(), s.getStudent().getUserId()) || (!recipients.isEmpty() && !d.getRecipientIds().contains(s.getStudent().getUserId()))) continue;
            boolean isTurnedIn = s.isTurnedIn();
            if (isTurnedIn) {
                turnedIn++;
            }
            if (s.getGrade() != null) {
                graded++;
            }
            if ("TURNED_IN".equals(s.getStatus())) {
                toReview++;
            }
        }
        d.setAssignedCount(a.isQuiz() || a.isQuestion() ? assigned : turnedIn);
        d.setTurnedInCount(turnedIn);
        d.setGradedCount(graded);
        d.setToReviewCount(toReview);
        return d;
    }

    // ------------------------------------------------------------------
    // Publishing / notifications
    // ------------------------------------------------------------------

    @Override
    @Scheduled(fixedDelay = 60000, initialDelay = 20000)
    public void publishScheduled() {
        List<Assignment> ready = assignmentRepository.findScheduledReady(new Timestamp(System.currentTimeMillis()));
        for (Assignment a : ready) {
            a.setStatus(Assignment.STATUS_PUBLISHED);
            a.setPublishedAt(new Timestamp(System.currentTimeMillis()));
            a.setScheduledAt(null);
            assignmentRepository.save(a);
            notifyPublished(a, a.getClassroom());
        }
    }

    @Override
    public void publishNow(Long assignmentId, Long teacherId) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null) {
            throw new IllegalArgumentException("Classwork not found");
        }
        assertTeacherClassroom(a.getClassroom().getClassroomId(), teacherId);
        a.setStatus(Assignment.STATUS_PUBLISHED);
        a.setPublishedAt(new Timestamp(System.currentTimeMillis()));
        a.setScheduledAt(null);
        assignmentRepository.save(a);
        notifyPublished(a, a.getClassroom());
    }

    private void notifyPublished(Assignment a, Classroom c) {
        String label = a.isQuiz() ? "quiz" : a.isQuestion() ? "question" : "assignment";
        String type = label.toUpperCase(java.util.Locale.ROOT);
        notifyAssigned(a, c, type, a.getTitle(), "New " + label + ": " + a.getTitle(),
                "classwork:" + a.getAssignmentId() + ":published");
    }

    private void notifyAssigned(Assignment a, Classroom c, String type, String title, String message, String key) {
        Long cid = c.getClassroomId();
        String link = "/classroom/classwork?id=" + a.getAssignmentId();
        List<Long> recipients = recipientRepository.findStudentIdsByAssignmentId(a.getAssignmentId());
        // Preserve existing per-user publication dedupe key format.
        if (recipients.isEmpty()) {
            notificationService.notifyClassroomMembers(cid, c.getTeacher() == null ? null : c.getTeacher().getUserId(), type, title, message, link, key);
        } else {
            for (Long uid : recipients) {
                if (classroomRepository.isMember(cid, uid)) notificationService.notifyUser(uid, cid, type, title, message, link, key == null ? null : key + ":u" + uid);
            }
        }
    }

    // ------------------------------------------------------------------
    // Rubric
    // ------------------------------------------------------------------

    @Override
    public void saveRubric(Long assignmentId, String title, String criteriaText, Long teacherId) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null) {
            throw new IllegalArgumentException("Classwork not found");
        }
        assertTeacherClassroom(a.getClassroom().getClassroomId(), teacherId);
        Rubric rubric = rubricRepository.findByAssignmentId(assignmentId);
        if (rubric == null) {
            rubric = new Rubric();
            rubric.setAssignment(a);
        }
        rubric.setTitle(title == null || title.isBlank() ? "Rubric" : title.trim());
        rubricRepository.save(rubric);
        rubricCriterionRepository.deleteByRubricId(rubric.getRubricId());

        int position = 0;
        if (criteriaText != null) {
            for (String line : criteriaText.split("\\r?\\n")) {
                String row = line.trim();
                if (row.isEmpty()) {
                    continue;
                }
                String[] parts = row.split("\\|", -1);
                String criterionTitle = parts.length > 0 ? parts[0].trim() : "";
                if (criterionTitle.isEmpty()) {
                    continue;
                }
                if (criterionTitle.length() > 200) {
                    throw new IllegalArgumentException("Rubric criterion title too long");
                }
                String description = parts.length > 1 ? parts[1].trim() : null;
                Integer points = null;
                if (parts.length > 2 && !parts[2].trim().isEmpty()) {
                    try {
                        points = Integer.parseInt(parts[2].trim());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Rubric points must be a number");
                    }
                    if (points < 0) {
                        throw new IllegalArgumentException("Rubric points cannot be negative");
                    }
                }
                RubricCriterion criterion = new RubricCriterion();
                criterion.setRubric(rubric);
                criterion.setTitle(criterionTitle);
                criterion.setDescription(description == null || description.isEmpty() ? null
                        : HtmlUtil.sanitizeRichText(description, 2000));
                criterion.setMaxPoints(points);
                criterion.setPosition(position++);
                rubricCriterionRepository.save(criterion);
            }
        }
    }

    // ------------------------------------------------------------------
    // Reuse
    // ------------------------------------------------------------------

    @Override
    public Long reuseClasswork(Long sourceAssignmentId, Long targetClassroomId, Long teacherId, String status) {
        Assignment source = assignmentRepository.findById(sourceAssignmentId);
        if (source == null) {
            throw new IllegalArgumentException("Classwork not found");
        }
        assertTeacherClassroom(source.getClassroom().getClassroomId(), teacherId);
        Classroom target = assertTeacherClassroom(targetClassroomId, teacherId);
        if (target.isArchived()) {
            throw new IllegalStateException("This classroom is archived");
        }

        Assignment copy = new Assignment();
        copy.setClassroom(target);
        copy.setTitle(source.getTitle());
        copy.setDescription(source.getDescription());
        copy.setClassworkType(source.getClassworkType());
        copy.setDueDate(source.getDueDate());
        copy.setMaxPoints(source.getMaxPoints());
        copy.setAllowLate(source.getAllowLate());
        copy.setAllowEditAnswers(source.getAllowEditAnswers());
        copy.setAllowPeerReply(source.getAllowPeerReply());
        copy.setShowClassSummary(source.getShowClassSummary());

        String requested = status == null ? Assignment.STATUS_DRAFT : status.trim().toUpperCase(Locale.ROOT);
        if (!Assignment.STATUS_DRAFT.equals(requested)
                && !Assignment.STATUS_PUBLISHED.equals(requested)
                && !Assignment.STATUS_SCHEDULED.equals(requested)) {
            requested = Assignment.STATUS_DRAFT;
        }
        copy.setStatus(requested);
        if (Assignment.STATUS_PUBLISHED.equals(requested)) {
            copy.setPublishedAt(new Timestamp(System.currentTimeMillis()));
        }

        // Re-map the topic name into the target classroom (create if missing).
        if (source.getTopic() != null && !source.getTopic().isBlank()) {
            applyTopic(copy, target, null, source.getTopic());
        }

        assignmentRepository.save(copy);

        // Content attachments only (never submissions).
        for (AssignmentAttachment att : attachmentRepository.findByAssignmentId(sourceAssignmentId)) {
            if (att.getLinkUrl() != null) {
                saveLinkAttachments(copy, List.of(att.getLinkUrl()));
            } else if (att.getStoredName() != null) {
                copyStoredFile(copy, att);
            }
        }

        // Quiz questions and options.
        if (source.isQuiz()) {
            for (QuizQuestion q : quizQuestionRepository.findByAssignmentId(sourceAssignmentId)) {
                QuizQuestion qc = new QuizQuestion();
                qc.setAssignment(copy);
                qc.setQuestionText(q.getQuestionText());
                qc.setQuestionType(q.getQuestionType());
                qc.setPoints(q.getPoints());
                qc.setCorrectAnswer(q.getCorrectAnswer());
                qc.setPosition(q.getPosition());
                quizQuestionRepository.save(qc);
                for (QuizOption o : quizOptionRepository.findByQuestionId(q.getQuestionId())) {
                    QuizOption oc = new QuizOption();
                    oc.setQuestion(qc);
                    oc.setOptionText(o.getOptionText());
                    oc.setCorrect(o.getCorrect());
                    oc.setPosition(o.getPosition());
                    quizOptionRepository.save(oc);
                }
            }
        }

        // Question options.
        if (source.isQuestion()) {
            for (QuestionOption o : questionOptionRepository.findByAssignmentId(sourceAssignmentId)) {
                QuestionOption oc = new QuestionOption();
                oc.setAssignment(copy);
                oc.setOptionText(o.getOptionText());
                oc.setPosition(o.getPosition());
                questionOptionRepository.save(oc);
            }
        }

        // Rubric.
        Rubric sourceRubric = rubricRepository.findByAssignmentId(sourceAssignmentId);
        if (sourceRubric != null) {
            Rubric rubric = new Rubric();
            rubric.setAssignment(copy);
            rubric.setTitle(sourceRubric.getTitle());
            rubricRepository.save(rubric);
            for (RubricCriterion cr : rubricCriterionRepository.findByRubricId(sourceRubric.getRubricId())) {
                RubricCriterion cc = new RubricCriterion();
                cc.setRubric(rubric);
                cc.setTitle(cr.getTitle());
                cc.setDescription(cr.getDescription());
                cc.setMaxPoints(cr.getMaxPoints());
                cc.setPosition(cr.getPosition());
                rubricCriterionRepository.save(cc);
            }
        }

        if (copy.isPublished()) {
            notifyPublished(copy, target);
        }
        return copy.getAssignmentId();
    }

    private void copyStoredFile(Assignment assignment, AssignmentAttachment att) {
        Path dir = storageDir();
        Path sourcePath = dir.resolve(att.getStoredName()).normalize();
        if (!sourcePath.startsWith(dir.normalize()) || !Files.exists(sourcePath)) {
            return;
        }
        String ext = extension(att.getOriginalName() == null ? att.getStoredName() : att.getOriginalName());
        String stored = UUID.randomUUID().toString().replace("-", "")
                + (ext.isEmpty() ? "" : "." + ext);
        Path target = dir.resolve(stored).normalize();
        try {
            Files.createDirectories(dir);
            Files.copy(sourcePath, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            return;
        }
        AssignmentAttachment copy = new AssignmentAttachment();
        copy.setAssignment(assignment);
        copy.setStoredName(stored);
        copy.setOriginalName(att.getOriginalName());
        copy.setContentType(att.getContentType());
        copy.setFileSize(att.getFileSize());
        attachmentRepository.save(copy);
    }

    // ------------------------------------------------------------------
    // Delete
    // ------------------------------------------------------------------

    @Override
    public void deleteAssignment(Long assignmentId, Long teacherId) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null) {
            return;
        }
        assertTeacherClassroom(a.getClassroom().getClassroomId(), teacherId);

        for (AssignmentAttachment att : attachmentRepository.findByAssignmentId(assignmentId)) {
            deleteStoredFile(att.getStoredName());
        }
        for (AssignmentSubmission sub : submissionRepository.findByAssignmentId(assignmentId)) {
            if (sub.getFilePath() != null) {
                deleteSubmissionFile(sub.getFilePath());
            }
        }

        // Quiz answers -> attempts -> options/questions
        for (var attempt : quizAttemptRepository.findByAssignmentId(assignmentId)) {
            quizAnswerRepository.deleteByAttemptId(attempt.getAttemptId());
        }
        quizAttemptRepository.deleteByAssignmentId(assignmentId);
        for (QuizQuestion q : quizQuestionRepository.findByAssignmentId(assignmentId)) {
            quizOptionRepository.deleteByQuestionId(q.getQuestionId());
        }
        quizQuestionRepository.deleteByAssignmentId(assignmentId);
        questionOptionRepository.deleteByAssignmentId(assignmentId);
        questionResponseRepository.deleteByAssignmentId(assignmentId);

        Rubric rubric = rubricRepository.findByAssignmentId(assignmentId);
        if (rubric != null) {
            rubricScoreRepository.deleteByRubricId(rubric.getRubricId());
            rubricCriterionRepository.deleteByRubricId(rubric.getRubricId());
            rubricRepository.delete(rubric);
        }

        commentRepository.deleteByAssignmentId(assignmentId);
        recipientRepository.deleteByAssignmentId(assignmentId);
        attachmentRepository.deleteByAssignmentId(assignmentId);
        submissionRepository.deleteByAssignmentId(assignmentId);
        assignmentRepository.delete(a);
    }

    /** Deletes attempts through the entity manager so cascade-free SQL stays portable. */
    private void deleteQuizAttempts(Long assignmentId) {
        quizAttemptRepository.deleteByAssignmentId(assignmentId);
    }

    private void deleteQuestionResponses(Long assignmentId) {
        questionResponseRepository.deleteByAssignmentId(assignmentId);
    }

    // ------------------------------------------------------------------
    // Storage helpers
    // ------------------------------------------------------------------

    private Path storageDir() {
        String configured = System.getProperty("gc.classwork.upload.dir");
        if (configured != null && !configured.isBlank()) {
            return Paths.get(configured);
        }
        return Paths.get(System.getProperty("user.home"),
                ".googleclassroom", "uploads", "classwork");
    }

    private void deleteStoredFile(String storedName) {
        if (storedName == null || storedName.isBlank()) {
            return;
        }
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

    private void deleteSubmissionFile(String storedName) {
        try {
            Path dir = Paths.get(System.getProperty("user.home"),
                    ".googleclassroom", "uploads", "submissions").normalize();
            Path p = dir.resolve(storedName).normalize();
            if (p.startsWith(dir)) {
                Files.deleteIfExists(p);
            }
        } catch (IOException ignored) {
            // best effort
        }
    }

    private String extension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    /** Accepts the HTML datetime-local value and plain SQL timestamp text. */
    private Timestamp parseTimestamp(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().replace('T', ' ');
        if (normalized.length() == 16) {
            normalized = normalized + ":00";
        }
        try {
            return Timestamp.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid date/time value");
        }
    }
}








