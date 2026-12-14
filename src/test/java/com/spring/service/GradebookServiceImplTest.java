package com.spring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.spring.dto.AssignmentDTO;
import com.spring.dto.GradebookDTO;
import com.spring.dto.GradebookRowDTO;
import com.spring.entity.Assignment;
import com.spring.entity.AssignmentSubmission;
import com.spring.entity.ClassMember;
import com.spring.entity.Classroom;
import com.spring.entity.User;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.AssignmentSubmissionRepository;
import com.spring.repository.ClassroomRepository;

class GradebookServiceImplTest {

    private static final long CLASSROOM_ID = 1L;
    private static final long TEACHER_ID = 10L;
    private static final long ALICE_ID = 20L;
    private static final long BOB_ID = 21L;

    private ClassroomRepository classroomRepository;
    private AssignmentSubmissionRepository submissionRepository;
    private AssignmentService assignmentService;
    private GradebookServiceImpl service;

    private AssignmentDTO gradedOverdue;
    private AssignmentDTO missingOverdue;
    private AssignmentDTO futureUngraded;
    private AssignmentDTO quiz;

    private User alice;
    private User bob;

    @BeforeEach
    void setUp() {
        classroomRepository = mock(ClassroomRepository.class);
        submissionRepository = mock(AssignmentSubmissionRepository.class);
        AssignmentRepository assignmentRepository = mock(AssignmentRepository.class);
        assignmentService = mock(AssignmentService.class);
        service = new GradebookServiceImpl(classroomRepository, assignmentRepository,
                submissionRepository, assignmentService);

        long now = System.currentTimeMillis();
        Timestamp overdue = new Timestamp(now - 2L * 24L * 60L * 60L * 1000L);
        Timestamp future = new Timestamp(now + 2L * 24L * 60L * 60L * 1000L);

        gradedOverdue = assignment(100L, 100, overdue);
        missingOverdue = assignment(101L, 50, overdue);
        futureUngraded = assignment(102L, 25, future);
        quiz = new AssignmentDTO();
        quiz.setAssignmentId(103L);
        quiz.setClassworkType("QUIZ");
        quiz.setStatus("PUBLISHED");
        quiz.setMaxPoints(20);

        alice = user(ALICE_ID, "Alice");
        bob = user(BOB_ID, "Bob");
    }

    @Test
    void teacherViewCountsOnlyGradedAndOverdueMissingPoints() {
        Classroom classroom = classroom(TEACHER_ID);
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(classroom);
        when(assignmentService.listByClassroom(CLASSROOM_ID, TEACHER_ID))
                .thenReturn(List.of(gradedOverdue, missingOverdue, futureUngraded, quiz));

        AssignmentSubmission aliceSubmission = submission(100L, alice, 80);
        when(submissionRepository.findByAssignmentIds(anyCollection()))
                .thenReturn(List.of(aliceSubmission));
        when(classroomRepository.findMembersByClassroomId(CLASSROOM_ID))
                .thenReturn(List.of(member(alice), member(bob)));

        GradebookDTO book = service.buildGradebook(CLASSROOM_ID, TEACHER_ID);

        assertEquals(2, book.getRows().size(), "one row per member");
        assertEquals(3, book.getAssignments().size(), "quiz is not part of this matrix");

        GradebookRowDTO aliceRow = row(book, ALICE_ID);
        assertEquals(80, aliceRow.getEarnedPoints());
        // 100 graded + 50 overdue missing; the future ungraded item is excluded.
        assertEquals(150, aliceRow.getPossiblePoints());
        assertEquals(53.3, aliceRow.getPercent(), 0.001);
        assertEquals(1, aliceRow.getMissingCount());
        assertEquals(1, aliceRow.getGradedCount());
        assertNotNull(aliceRow.getCells().get(100L));

        GradebookRowDTO bobRow = row(book, BOB_ID);
        assertEquals(0, bobRow.getEarnedPoints());
        assertEquals(150, bobRow.getPossiblePoints());
        assertEquals(0.0, bobRow.getPercent(), 0.001);
        assertEquals(2, bobRow.getMissingCount());
        assertEquals(0, bobRow.getGradedCount());

        assertEquals(80, book.getClassEarned());
        assertEquals(300, book.getClassPossible());
        assertEquals(26.7, book.getClassAveragePercent(), 0.001);
    }

    @Test
    void studentViewContainsOnlyThatStudent() {
        Classroom classroom = classroom(TEACHER_ID);
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(classroom);
        when(classroomRepository.isMember(CLASSROOM_ID, ALICE_ID)).thenReturn(true);
        when(assignmentService.listByClassroom(CLASSROOM_ID, ALICE_ID))
                .thenReturn(List.of(gradedOverdue, missingOverdue, futureUngraded, quiz));
        when(submissionRepository.findByAssignmentIds(anyCollection()))
                .thenReturn(List.of(submission(100L, alice, 80)));
        when(classroomRepository.findMembersByClassroomId(CLASSROOM_ID))
                .thenReturn(List.of(member(alice), member(bob)));

        GradebookDTO book = service.buildGradebook(CLASSROOM_ID, ALICE_ID);

        assertEquals(1, book.getRows().size(), "students only see their own row");
        assertEquals(ALICE_ID, book.getRows().get(0).getStudentId());
        assertEquals("Alice", book.getRows().get(0).getStudentName());
        assertEquals(80, book.getRows().get(0).getEarnedPoints());
    }

    @Test
    void nonMemberIsRejected() {
        Classroom classroom = classroom(TEACHER_ID);
        when(classroomRepository.findById(CLASSROOM_ID)).thenReturn(classroom);
        when(classroomRepository.isMember(CLASSROOM_ID, 999L)).thenReturn(false);

        org.junit.jupiter.api.Assertions.assertThrows(SecurityException.class,
                () -> service.buildGradebook(CLASSROOM_ID, 999L));
    }

    private GradebookRowDTO row(GradebookDTO book, long studentId) {
        return book.getRows().stream()
                .filter(r -> Long.valueOf(studentId).equals(r.getStudentId()))
                .findFirst()
                .orElseThrow();
    }

    private AssignmentDTO assignment(long id, Integer maxPoints, Timestamp due) {
        AssignmentDTO dto = new AssignmentDTO();
        dto.setAssignmentId(id);
        dto.setClassworkType("ASSIGNMENT");
        dto.setStatus("PUBLISHED");
        dto.setTitle("Assignment " + id);
        dto.setMaxPoints(maxPoints);
        dto.setDueDate(due);
        return dto;
    }

    private Classroom classroom(long teacherId) {
        Classroom classroom = new Classroom();
        classroom.setClassroomId(CLASSROOM_ID);
        classroom.setClassName("Test class");
        classroom.setTeacher(user(teacherId, "Teacher"));
        return classroom;
    }

    private AssignmentSubmission submission(long assignmentId, User student, int grade) {
        Assignment assignment = new Assignment();
        assignment.setAssignmentId(assignmentId);
        assignment.setDueDate(gradedOverdue.getDueDate());
        AssignmentSubmission submission = new AssignmentSubmission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setGrade(grade);
        submission.setStatus(AssignmentSubmission.STATUS_TURNED_IN);
        submission.setSubmittedAt(new Timestamp(System.currentTimeMillis()));
        return submission;
    }

    private ClassMember member(User student) {
        ClassMember member = new ClassMember();
        member.setStudent(student);
        return member;
    }

    private User user(long id, String name) {
        User user = new User();
        user.setUserId(id);
        user.setFullName(name);
        return user;
    }
}
