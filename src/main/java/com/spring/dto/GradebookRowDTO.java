package com.spring.dto;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GradebookRowDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long studentId;
    private String studentName;
    private Map<Long, SubmissionDTO> cells = new LinkedHashMap<>();
    private int earnedPoints;
    private int possiblePoints;
    private Double percent;
    private int missingCount;
    private int gradedCount;
}
