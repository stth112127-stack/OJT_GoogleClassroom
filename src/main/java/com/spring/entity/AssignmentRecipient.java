package com.spring.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

/**
 * Optional recipient restriction. When an assignment has no rows here it is
 * assigned to every member of the classroom.
 */
@Entity
@Table(name = "assignment_recipients",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_assignment_recipient",
                columnNames = {"assignment_id", "student_id"}))
@Getter
@Setter
public class AssignmentRecipient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recipient_id")
    private Long recipientId;

    @ManyToOne
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;
}
