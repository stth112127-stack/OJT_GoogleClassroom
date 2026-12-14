package com.spring.entity;

import java.sql.Timestamp;

import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "classrooms")
@Getter
@Setter
public class Classroom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "classroom_id")
    private Long classroomId;

    @Column(name = "class_name", nullable = false)
    private String className;

    private String section;

    private String subject;

    private String room;

    @Column(name = "class_code", unique = true, nullable = false)
    private String classCode;

    // NEW FIELD
    @Column(name = "class_code_enabled", nullable = false)
    private boolean classCodeEnabled = true;

    @ManyToOne
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    /**
     * Archived classrooms stay fully readable and keep every assignment,
     * material, announcement, submission and grade. They are only removed
     * from the active class lists and cannot accept new members/content.
     */
    @Column(name = "archived")
    private Boolean archived = Boolean.FALSE;

    @Column(name = "archived_at")
    private Timestamp archivedAt;

    public boolean isArchived() {
        return Boolean.TRUE.equals(archived);
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }
}