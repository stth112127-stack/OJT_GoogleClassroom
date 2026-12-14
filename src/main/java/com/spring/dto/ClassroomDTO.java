package com.spring.dto;

import java.io.Serializable;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ClassroomDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long classroomId;

    @NotBlank(message = "{error.className.required}")
    @Size(max = 100, message = "{error.className.size}")
    private String className;

    @Size(max = 50, message = "{error.section.size}")
    private String section;

    @Size(max = 100, message = "{error.subject.size}")
    private String subject;

    @Size(max = 50, message = "{error.room.size}")
    private String room;

    private String classCode;

    private boolean classCodeEnabled = true;

    private boolean archived;

    private UserDTO teacher;
}