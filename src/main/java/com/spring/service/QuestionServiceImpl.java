

package com.spring.service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.QuestionResponseDTO;
import com.spring.entity.Assignment;
import com.spring.entity.Classroom;
import com.spring.entity.QuestionOption;
import com.spring.entity.QuestionResponse;
import com.spring.repository.AssignmentRecipientRepository;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.QuestionOptionRepository;
import com.spring.repository.QuestionResponseRepository;
import com.spring.repository.UserRepository;
import com.spring.util.HtmlUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class QuestionServiceImpl implements QuestionService {

    private final AssignmentRepository assignmentRepository;
    private final NotificationService notificationService;
    private final ClassroomRepository classroomRepository;
    private final UserRepository userRepository;
    private final AssignmentRecipientRepository recipientRepository;
    private final QuestionOptionRepository optionRepository;
    private final QuestionResponseRepository responseRepository;

    private Assignment getQuestion(Long assignmentId) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null || !a.isQuestion()) {
            throw new IllegalArgumentException("Question not found");
        }
        return a;
    }

    @Override
    public QuestionResponseDTO submitResponse(Long assignmentId, Long studentId,
                                              String responseText, Long optionId) {
        Assignment a = getQuestion(assignmentId);
        Classroom c = a.getClassroom();
        if (c == null || c.isArchived()) {
            throw new IllegalStateException("This classroom is archived");
        }
        if (!a.isPublished()) {
            throw new SecurityException("This question is not published");
        }
        if (!classroomRepository.isMember(c.getClassroomId(), studentId)) {
            throw new SecurityException("Not enrolled in this classroom");
        }
        if (!recipientRepository.findStudentIdsByAssignmentId(assignmentId).isEmpty()
                && !recipientRepository.exists(assignmentId, studentId)) {
            throw new SecurityException("This question is not assigned to you");
        }

        // A student may submit each question only once, even if the old
        // allowEditAnswers setting is enabled.
        QuestionResponse existing = responseRepository.findByAssignmentAndStudent(assignmentId, studentId);
        if (existing != null) {
            throw new IllegalStateException("You have already submitted your answer");
        }

        List<QuestionOption> options = optionRepository.findByAssignmentId(assignmentId);
        String cleanText = null;
        Long validOption = null;
        if (!options.isEmpty()) {
            if (optionId == null) {
                throw new IllegalArgumentException("Choose an answer");
            }
            validOption = options.stream().filter(o -> Objects.equals(o.getOptionId(), optionId))
                    .map(QuestionOption::getOptionId).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid answer option"));
        } else {
            cleanText = HtmlUtil.sanitizeRichText(responseText, 20000);
            if (cleanText == null || cleanText.isBlank()) {
                throw new IllegalArgumentException("Enter a response");
            }
        }

        QuestionResponse response = new QuestionResponse();
        response.setAssignment(a);
        response.setStudent(userRepository.findById(studentId));
        if (response.getStudent() == null) {
            throw new IllegalArgumentException("User not found");
        }
        response.setResponseText(cleanText);
        response.setOptionId(validOption);
        response.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        responseRepository.save(response);
        notificationService.notifyUser(c.getTeacher().getUserId(), c.getClassroomId(), "QUESTION_ANSWERED", "Question answered",
                response.getStudent().getFullName() + " answered " + a.getTitle(),
                "/classroom/classwork?id=" + assignmentId, "question:" + response.getResponseId() + ":answered");
        return toDto(response);
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponseDTO myResponse(Long assignmentId, Long studentId) {
        QuestionResponse r = responseRepository.findByAssignmentAndStudent(assignmentId, studentId);
        return r == null ? null : toDto(r);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponseDTO> listResponses(Long assignmentId, Long teacherId) {
        Assignment a = getQuestion(assignmentId);
        Classroom c = a.getClassroom();
        if (c == null || c.getTeacher() == null
                || !Objects.equals(c.getTeacher().getUserId(), teacherId)) {
            throw new SecurityException("Only the classroom teacher can view responses");
        }
        return responseRepository.findByAssignmentId(assignmentId).stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public void gradeResponse(Long responseId, Long teacherId, Integer grade, String feedback) {
        QuestionResponse r = responseRepository.findById(responseId);
        if (r == null) {
            throw new IllegalArgumentException("Response not found");
        }
        Assignment a = r.getAssignment();
        Classroom c = a.getClassroom();
        if (c == null || c.getTeacher() == null
                || !Objects.equals(c.getTeacher().getUserId(), teacherId)) {
            throw new SecurityException("Only the classroom teacher can grade");
        }
        if (grade != null && grade < 0) {
            throw new IllegalArgumentException("Grade cannot be negative");
        }
        if (grade != null && a.getMaxPoints() != null && grade > a.getMaxPoints()) {
            throw new IllegalArgumentException("Grade cannot exceed maximum points");
        }
        r.setGrade(grade);
        r.setFeedback(feedback == null ? null : HtmlUtil.sanitizeRichText(feedback, 5000));
        r.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        responseRepository.save(r);
    }

    private QuestionResponseDTO toDto(QuestionResponse r) {
        QuestionResponseDTO d = new QuestionResponseDTO();
        d.setResponseId(r.getResponseId());
        d.setAssignmentId(r.getAssignment().getAssignmentId());
        d.setStudentId(r.getStudent() == null ? null : r.getStudent().getUserId());
        d.setStudentName(r.getStudent() == null ? null : r.getStudent().getFullName());
        d.setResponseText(r.getResponseText());
        d.setOptionId(r.getOptionId());
        d.setGrade(r.getGrade());
        d.setFeedback(r.getFeedback());
        d.setCreatedAt(r.getCreatedAt());
        return d;
    }
}




