
package com.spring.entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import java.util.Set;
import java.util.LinkedHashSet;
import javax.persistence.ElementCollection;
import javax.persistence.CollectionTable;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "materials")
@Getter
@Setter
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "material_id")
    private Integer materialId;

    @ManyToOne
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "file_url", length = 500)
    private String fileUrl;

    @Column(name = "topic", length = 120)
    private String topic;

    @Column(name = "published", nullable = false)
    private boolean published = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Timestamp createdAt;

    // Empty set means all enrolled students (including legacy materials).
    @ElementCollection
    @CollectionTable(name = "material_recipients", joinColumns = @JoinColumn(name = "material_id"))
    @Column(name = "student_id", nullable = false)
    private Set<Long> recipientIds = new LinkedHashSet<>();

    @OneToMany(mappedBy = "material", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("attachmentId ASC")
    private List<MaterialAttachment> attachments = new ArrayList<>();
}




