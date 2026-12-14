package com.spring.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RubricDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long rubricId;
    private Long assignmentId;
    private String title;
    private List<RubricCriterionDTO> criteria = new ArrayList<>();
}
