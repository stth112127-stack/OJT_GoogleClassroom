package com.spring.dto;

import java.io.Serializable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RubricCriterionDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long criterionId;
    private Long rubricId;
    private String title;
    private String description;
    private Integer maxPoints;
    private int position;
}
