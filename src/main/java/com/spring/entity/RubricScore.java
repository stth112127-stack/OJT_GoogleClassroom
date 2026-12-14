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

@Entity
@Table(name = "rubric_scores",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_rubric_score",
                columnNames = {"criterion_id", "student_id"}))
@Getter
@Setter
public class RubricScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "score_id")
    private Long scoreId;

    @ManyToOne
    @JoinColumn(name = "criterion_id", nullable = false)
    private RubricCriterion criterion;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "points")
    private Integer points;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;
}
