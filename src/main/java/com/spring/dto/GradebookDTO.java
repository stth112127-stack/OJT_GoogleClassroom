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
public class GradebookDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long classroomId;
    private List<AssignmentDTO> assignments = new ArrayList<>();
    private List<GradebookRowDTO> rows = new ArrayList<>();
    private int classEarned;
    private int classPossible;
    private Double classAveragePercent;
}
