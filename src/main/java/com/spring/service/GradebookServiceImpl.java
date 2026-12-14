package com.spring.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.AssignmentDTO;
import com.spring.dto.GradebookDTO;
import com.spring.dto.GradebookRowDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.entity.AssignmentSubmission;
import com.spring.entity.ClassMember;
import com.spring.entity.Classroom;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.AssignmentSubmissionRepository;
import com.spring.repository.ClassroomRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GradebookServiceImpl implements GradebookService {

    private final ClassroomRepository classroomRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentService assignmentService;

    @Override
    public GradebookDTO buildGradebook(Long classroomId, Long requesterId) {
        Classroom c = classroomRepository.findById(classroomId);
        if (c == null) {
            throw new IllegalArgumentException("Classroom not found");
        }
        boolean teacher = c.getTeacher() != null
                && Objects.equals(c.getTeacher().getUserId(), requesterId);
        if (!teacher && !classroomRepository.isMember(classroomId, requesterId)) {
            throw new SecurityException("Not allowed");
        }

        List<AssignmentDTO> assignments = assignmentService.listByClassroom(classroomId, requesterId).stream()
                .filter(a -> a.isAssignment())
                .filter(a -> teacher || a.isPublished())
                .collect(Collectors.toList());
        List<Long> ids = assignments.stream().map(AssignmentDTO::getAssignmentId).collect(Collectors.toList());
        Map<Long, List<AssignmentSubmission>> byAssignment = submissionRepository
                .findByAssignmentIds(ids).stream()
                .collect(Collectors.groupingBy(s -> s.getAssignment().getAssignmentId()));

        List<GradebookRowDTO> rows = new ArrayList<>();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        if (teacher) {
            for (ClassMember member : classroomRepository.findMembersByClassroomId(classroomId)) {
                if (member.getStudent() == null) {
                    continue;
                }
                rows.add(buildRow(assignments, byAssignment, member.getStudent().getUserId(),
                        member.getStudent().getFullName(), now));
            }
        } else {
            var me = classroomRepository.findMembersByClassroomId(classroomId).stream()
                    .filter(m -> m.getStudent() != null
                            && Objects.equals(m.getStudent().getUserId(), requesterId))
                    .findFirst().orElse(null);
            String fullName = me != null && me.getStudent() != null ? me.getStudent().getFullName() : null;
            rows.add(buildRow(assignments, byAssignment, requesterId, fullName, now));
        }

        GradebookDTO book = new GradebookDTO();
        book.setClassroomId(classroomId);
        book.setAssignments(assignments);
        book.setRows(rows);
        int classEarned = 0;
        int classPossible = 0;
        for (GradebookRowDTO row : rows) {
            classEarned += row.getEarnedPoints();
            classPossible += row.getPossiblePoints();
        }
        book.setClassEarned(classEarned);
        book.setClassPossible(classPossible);
        book.setClassAveragePercent(classPossible == 0 ? null
                : round(100.0 * classEarned / classPossible));
        return book;
    }

    private GradebookRowDTO buildRow(List<AssignmentDTO> assignments,
                                     Map<Long, List<AssignmentSubmission>> byAssignment,
                                     Long studentId, String studentName, Timestamp now) {
        GradebookRowDTO row = new GradebookRowDTO();
        row.setStudentId(studentId);
        row.setStudentName(studentName);
        Map<Long, AssignmentSubmission> mine = new HashMap<>();
        for (AssignmentDTO a : assignments) {
            for (AssignmentSubmission s : byAssignment.getOrDefault(a.getAssignmentId(), List.of())) {
                if (s.getStudent() != null && Objects.equals(s.getStudent().getUserId(), studentId)) {
                    mine.put(a.getAssignmentId(), s);
                }
            }
        }
        int earned = 0;
        int possible = 0;
        int missing = 0;
        int graded = 0;
        for (AssignmentDTO a : assignments) {
            AssignmentSubmission sub = mine.get(a.getAssignmentId());
            if (sub != null) {
                SubmissionDTO dto = toDto(sub);
                row.getCells().put(a.getAssignmentId(), dto);
            }
            if (a.getMaxPoints() == null) {
                continue;
            }
            boolean isMissing = sub == null
                    || (!sub.isTurnedIn() && a.getDueDate() != null && a.getDueDate().before(now));
            if (sub != null && sub.getGrade() != null) {
                earned += sub.getGrade();
                possible += a.getMaxPoints();
                graded++;
            } else if (isMissing && a.getDueDate() != null && a.getDueDate().before(now)) {
                possible += a.getMaxPoints();
                missing++;
            }
        }
        row.setEarnedPoints(earned);
        row.setPossiblePoints(possible);
        row.setPercent(possible == 0 ? null : round(100.0 * earned / possible));
        row.setMissingCount(missing);
        row.setGradedCount(graded);
        return row;
    }

    private SubmissionDTO toDto(AssignmentSubmission s) {
        SubmissionDTO d = new SubmissionDTO();
        d.setSubmissionId(s.getSubmissionId());
        d.setAssignmentId(s.getAssignment().getAssignmentId());
        d.setStudentId(s.getStudent() == null ? null : s.getStudent().getUserId());
        d.setStudentName(s.getStudent() == null ? null : s.getStudent().getFullName());
        d.setOriginalName(s.getOriginalName());
        d.setTextAnswer(s.getTextAnswer());
        d.setLinkUrl(s.getLinkUrl());
        d.setStatus(s.getStatus());
        d.setSubmittedAt(s.getSubmittedAt());
        d.setReturnedAt(s.getReturnedAt());
        d.setGrade(s.getGrade());
        d.setFeedback(s.getFeedback());
        d.setLate(s.getAssignment().getDueDate() != null && s.getSubmittedAt() != null
                && s.getSubmittedAt().after(s.getAssignment().getDueDate()));
        return d;
    }

    private Double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
