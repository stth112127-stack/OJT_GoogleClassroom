package com.spring.entity;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "announcements")
@Getter
@Setter
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "announcement_id")
    private Long announcementId;

    @ManyToOne
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @ManyToOne
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "content", nullable = false,
            columnDefinition = "TEXT")
    private String content;

    @Column(name = "link_url", length = 2048)
    private String linkUrl;

    @Column(name = "all_students", nullable = false)
    private boolean allStudents = true;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "announcement_recipients",
        joinColumns = @JoinColumn(name = "announcement_id"),
        inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    private Set<User> recipients = new HashSet<>();

    @Column(name = "created_at",
            insertable = false, updatable = false)
    private Timestamp createdAt;
}