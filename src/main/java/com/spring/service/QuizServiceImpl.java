
package com.spring.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.QuizAnswerDTO;
import com.spring.dto.QuizAttemptDTO;
import com.spring.dto.QuizQuestionForm;
import com.spring.entity.Assignment;
import com.spring.entity.Classroom;
import com.spring.entity.QuizAnswer;
import com.spring.entity.QuizAttempt;
import com.spring.entity.QuizOption;
import com.spring.entity.QuizQuestion;
import com.spring.entity.User;
import com.spring.repository.AssignmentRecipientRepository;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.QuizAnswerRepository;
import com.spring.repository.QuizAttemptRepository;
import com.spring.repository.QuizOptionRepository;
import com.spring.repository.QuizQuestionRepository;
import com.spring.repository.UserRepository;
import com.spring.util.HtmlUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class QuizServiceImpl implements QuizService {

    private final AssignmentRepository assignmentRepository;
    private final NotificationService notificationService;
    private final ClassroomRepository classroomRepository;
    private final UserRepository userRepository;
    private final AssignmentRecipientRepository recipientRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizOptionRepository optionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAnswerRepository answerRepository;

    private Assignment teacherQuiz(Long assignmentId, Long teacherId) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null || !a.isQuiz()) {
            throw new IllegalArgumentException("Quiz not found");
        }
        Classroom c = a.getClassroom();
        if (c == null || c.getTeacher() == null || !Objects.equals(c.getTeacher().getUserId(), teacherId)) {
            throw new SecurityException("Only the classroom teacher can manage this quiz");
        }
        return a;
    }

    @Override
    public void addQuestion(Long assignmentId, QuizQuestionForm form, Long teacherId) {
        Assignment a = teacherQuiz(assignmentId, teacherId);
        if (form == null) {
            throw new IllegalArgumentException("Missing question");
        }
        saveQuestion(a, form, null);
        recomputePoints(a);
    }

    @Override
    public void updateQuestion(Long questionId, QuizQuestionForm form, Long teacherId) {
        QuizQuestion q = questionRepository.findById(questionId);
        if (q == null) {
            throw new IllegalArgumentException("Question not found");
        }
        Assignment a = teacherQuiz(q.getAssignment().getAssignmentId(), teacherId);
        saveQuestion(a, form, q);
        recomputePoints(a);
    }

    private void saveQuestion(Assignment a, QuizQuestionForm form, QuizQuestion existing) {
        String text = HtmlUtil.sanitizeRichText(form.getQuestionText(), 5000);
        if (text == null) {
            throw new IllegalArgumentException("Question text is required");
        }
        String type = form.getQuestionType() == null ? QuizQuestion.TYPE_MULTIPLE_CHOICE
                : form.getQuestionType().trim().toUpperCase(Locale.ROOT);
        if (!QuizQuestion.TYPE_MULTIPLE_CHOICE.equals(type)
                && !QuizQuestion.TYPE_TRUE_FALSE.equals(type)
                && !QuizQuestion.TYPE_SHORT_ANSWER.equals(type)) {
            throw new IllegalArgumentException("Unknown question type");
        }
        int points = form.getPoints() == null ? 1 : form.getPoints();
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative");
        }

        QuizQuestion q = existing == null ? new QuizQuestion() : existing;
        q.setAssignment(a);
        q.setQuestionText(text);
        q.setQuestionType(type);
        q.setPoints(points);
        if (q.getPosition() == null) {
            List<QuizQuestion> current = questionRepository.findByAssignmentId(a.getAssignmentId());
            q.setPosition(current.size());
        }
        if (QuizQuestion.TYPE_SHORT_ANSWER.equals(type)) {
            q.setCorrectAnswer(form.getCorrectAnswer() == null ? null : form.getCorrectAnswer().trim());
            questionRepository.save(q);
            if (existing != null) {
                optionRepository.deleteByQuestionId(q.getQuestionId());
            }
            return;
        }

        List<String> options = new ArrayList<>();
        int correctIndex = -1;
        if (QuizQuestion.TYPE_TRUE_FALSE.equals(type)) {
            options.add("True");
            options.add("False");
            String answer = form.getCorrectAnswer() == null ? "" : form.getCorrectAnswer().trim();
            correctIndex = "FALSE".equalsIgnoreCase(answer) ? 1 : 0;
        } else {
            String raw = form.getOptionsText();
            if (raw != null) {
                for (String line : raw.split("\\r?\\n")) {
                    String value = line.trim();
                    if (value.isEmpty()) {
                        continue;
                    }
                    if (value.startsWith("*")) {
                        if (correctIndex >= 0) {
                            throw new IllegalArgumentException("Mark exactly one correct option with *");
                        }
                        correctIndex = options.size();
                        value = value.substring(1).trim();
                    }
                    if (value.isEmpty()) {
                        continue;
                    }
                    if (value.length() > 500) {
                        throw new IllegalArgumentException("Option is too long");
                    }
                    options.add(value);
                }
            }
        }
        if (options.size() < 2) {
            throw new IllegalArgumentException("Add at least two options");
        }
        if (correctIndex < 0) {
            throw new IllegalArgumentException("Mark the correct option with * (or choose True/False)");
        }
        q.setCorrectAnswer(null);
        questionRepository.save(q);
        optionRepository.deleteByQuestionId(q.getQuestionId());
        for (int i = 0; i < options.size(); i++) {
            QuizOption o = new QuizOption();
            o.setQuestion(q);
            o.setOptionText(options.get(i));
            o.setCorrect(i == correctIndex);
            o.setPosition(i);
            optionRepository.save(o);
        }
    }

    private void recomputePoints(Assignment a) {
        int total = 0;
        for (QuizQuestion q : questionRepository.findByAssignmentId(a.getAssignmentId())) {
            total += q.getPoints() == null ? 0 : q.getPoints();
        }
        a.setMaxPoints(total);
        assignmentRepository.save(a);
    }

    @Override
    public void deleteQuestion(Long questionId, Long teacherId) {
        QuizQuestion q = questionRepository.findById(questionId);
        if (q == null) {
            return;
        }
        Assignment a = teacherQuiz(q.getAssignment().getAssignmentId(), teacherId);
        optionRepository.deleteByQuestionId(questionId);
        questionRepository.delete(q);
        recomputePoints(a);
    }

    @Override
    @Transactional(readOnly = true)
    public QuizAttemptDTO myAttempt(Long assignmentId, Long studentId) {
        QuizAttempt attempt = attemptRepository.findByAssignmentAndStudent(assignmentId, studentId);
        return attempt == null ? null : toDto(attempt, false);
    }

    @Override
    public QuizAttemptDTO submitAttempt(Long assignmentId, Long studentId,
                                        Map<Long, String> answers, Map<Long, Long> selectedOptions) {
        Assignment a = assignmentRepository.findById(assignmentId);
        if (a == null || !a.isQuiz()) {
            throw new IllegalArgumentException("Quiz not found");
        }
        Classroom c = a.getClassroom();
        if (c == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        if (c.isArchived()) {
            throw new IllegalStateException("This classroom is archived");
        }
        if (!a.isPublished()) {
            throw new SecurityException("This quiz is not available");
        }
        if (!classroomRepository.isMember(c.getClassroomId(), studentId)) {
            throw new SecurityException("Not enrolled");
        }
        if (!recipientRepository.findStudentIdsByAssignmentId(assignmentId).isEmpty()
                && !recipientRepository.exists(assignmentId, studentId)) {
            throw new SecurityException("This quiz is not assigned to you");
        }
        if (a.getDueDate() != null && a.getDueDate().before(new Timestamp(System.currentTimeMillis()))
                && Boolean.FALSE.equals(a.getAllowLate())) {
            throw new IllegalArgumentException("Late submissions are not allowed");
        }
        QuizAttempt attempt = attemptRepository.findByAssignmentAndStudent(assignmentId, studentId);
        User student = userRepository.findById(studentId);
        if (student == null) {
            throw new IllegalArgumentException("User not found");
        }
        if (attempt == null) {
            attempt = new QuizAttempt();
            attempt.setAssignment(a);
            attempt.setStudent(student);
            attempt.setStartedAt(new Timestamp(System.currentTimeMillis()));
        } else if (!QuizAttempt.STATUS_IN_PROGRESS.equalsIgnoreCase(attempt.getStatus())) {
            throw new IllegalStateException("This quiz was already submitted");
        }

        List<QuizQuestion> questions = questionRepository.findByAssignmentId(assignmentId);
        if (questions.isEmpty()) {
            throw new IllegalStateException("This quiz has no questions yet");
        }
        answerRepository.deleteByAttemptId(attempt.getAttemptId() == null ? -1L : attempt.getAttemptId());
        attempt.setSubmittedAt(new Timestamp(System.currentTimeMillis()));
        attempt.setStatus(QuizAttempt.STATUS_SUBMITTED);
        attemptRepository.save(attempt);

        int score = 0;
        for (QuizQuestion q : questions) {
            QuizAnswer answer = new QuizAnswer();
            answer.setAttempt(attempt);
            answer.setQuestion(q);
            int points = q.getPoints() == null ? 0 : q.getPoints();
            boolean correct = false;
            if (QuizQuestion.TYPE_SHORT_ANSWER.equalsIgnoreCase(q.getQuestionType())) {
                String text = answers == null ? null : answers.get(q.getQuestionId());
                answer.setAnswerText(text == null ? null : text.trim());
                String expected = q.getCorrectAnswer();
                if (expected != null && text != null
                        && expected.trim().equalsIgnoreCase(text.trim())) {
                    correct = true;
                }
            } else {
                Long selected = selectedOptions == null ? null : selectedOptions.get(q.getQuestionId());
                answer.setSelectedOptionId(selected);
                if (selected != null) {
                    QuizOption option = optionRepository.findById(selected);
                    if (option != null && Objects.equals(option.getQuestion().getQuestionId(), q.getQuestionId())) {
                        correct = Boolean.TRUE.equals(option.getCorrect());
                    } else {
                        answer.setSelectedOptionId(null);
                    }
                }
            }
            answer.setCorrect(correct);
            answer.setAwardedPoints(correct ? points : 0);
            answerRepository.save(answer);
            score += correct ? points : 0;
        }
        attempt.setScore(score);
        if (questions.stream().allMatch(q -> QuizQuestion.TYPE_MULTIPLE_CHOICE.equalsIgnoreCase(q.getQuestionType())
                || QuizQuestion.TYPE_TRUE_FALSE.equalsIgnoreCase(q.getQuestionType()))) {
            attempt.setStatus(QuizAttempt.STATUS_GRADED);
        }
        attemptRepository.save(attempt);
        notificationService.notifyUser(a.getClassroom().getTeacher().getUserId(), a.getClassroom().getClassroomId(),
                "QUIZ_SUBMITTED", "Quiz submitted", student.getFullName() + " completed " + a.getTitle(),
                "/classroom/classwork?id=" + assignmentId, "quiz:" + attempt.getAttemptId() + ":submitted");
        return toDto(attempt, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAttemptDTO> listAttempts(Long assignmentId, Long teacherId) {
        teacherQuiz(assignmentId, teacherId);
        return attemptRepository.findByAssignmentId(assignmentId).stream()
                .map(a -> toDto(a, true)).collect(Collectors.toList());
    }

    @Override
    public void returnAttempt(Long attemptId, Long teacherId, Integer score, String feedback) {
        QuizAttempt attempt = attemptRepository.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found");
        }
        Assignment a = teacherQuiz(attempt.getAssignment().getAssignmentId(), teacherId);
        if (score != null) {
            if (score < 0) {
                throw new IllegalArgumentException("Score cannot be negative");
            }
            if (a.getMaxPoints() != null && score > a.getMaxPoints()) {
                throw new IllegalArgumentException("Score cannot exceed maximum points");
            }
        }
        attempt.setScore(score == null ? 0 : score);
        attempt.setStatus(QuizAttempt.STATUS_GRADED);
        attempt.setReturned(Boolean.TRUE);
        attemptRepository.save(attempt);
        if (feedback != null && !feedback.isBlank()) {
            for (QuizAnswer answer : answerRepository.findByAttemptId(attemptId)) {
                if (answer.getFeedback() == null) {
                    answer.setFeedback(HtmlUtil.sanitizeRichText(feedback, 5000));
                    answerRepository.save(answer);
                }
            }
        }
    }

    @Override
    public void gradeAnswer(Long answerId, Long teacherId, Integer points, String feedback) {
        QuizAnswer answer = answerRepository.findById(answerId);
        if (answer == null) {
            throw new IllegalArgumentException("Answer not found");
        }
        QuizAttempt attempt = answer.getAttempt();
        Assignment a = teacherQuiz(attempt.getAssignment().getAssignmentId(), teacherId);
        int max = answer.getQuestion().getPoints() == null ? 0 : answer.getQuestion().getPoints();
        if (points != null && (points < 0 || points > max)) {
            throw new IllegalArgumentException("Points must be between 0 and " + max);
        }
        answer.setAwardedPoints(points);
        answer.setCorrect(points != null && points >= max);
        answer.setFeedback(feedback == null ? null : HtmlUtil.sanitizeRichText(feedback, 5000));
        answerRepository.save(answer);
        int total = 0;
        for (QuizAnswer current : answerRepository.findByAttemptId(attempt.getAttemptId())) {
            total += current.getAwardedPoints() == null ? 0 : current.getAwardedPoints();
        }
        attempt.setScore(total);
        attemptRepository.save(attempt);
    }

    private QuizAttemptDTO toDto(QuizAttempt attempt, boolean teacherView) {
        QuizAttemptDTO dto = new QuizAttemptDTO();
        dto.setAttemptId(attempt.getAttemptId());
        dto.setAssignmentId(attempt.getAssignment().getAssignmentId());
        dto.setStudentId(attempt.getStudent() == null ? null : attempt.getStudent().getUserId());
        dto.setStudentName(attempt.getStudent() == null ? null : attempt.getStudent().getFullName());
        dto.setStartedAt(attempt.getStartedAt());
        dto.setSubmittedAt(attempt.getSubmittedAt());
        dto.setScore(attempt.getScore());
        dto.setStatus(attempt.getStatus());
        dto.setReturned(Boolean.TRUE.equals(attempt.getReturned()));
        for (QuizAnswer answer : answerRepository.findByAttemptId(attempt.getAttemptId())) {
            QuizAnswerDTO a = new QuizAnswerDTO();
            a.setAnswerId(answer.getAnswerId());
            a.setQuestionId(answer.getQuestion().getQuestionId());
            a.setSelectedOptionId(answer.getSelectedOptionId());
            a.setAnswerText(answer.getAnswerText());
            if (teacherView) {
                a.setCorrect(answer.getCorrect());
                a.setAwardedPoints(answer.getAwardedPoints());
                a.setFeedback(answer.getFeedback());
            } else if (Boolean.TRUE.equals(attempt.getReturned())) {
                // Returned work exposes the awarded points and feedback to the
                // student, but never the correct-answer flags.
                a.setAwardedPoints(answer.getAwardedPoints());
                a.setFeedback(answer.getFeedback());
            }
            dto.getAnswers().add(a);
        }
        return dto;
    }
}




