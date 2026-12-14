
package com.spring.dto;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MaterialDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer materialId;

    private Long classroomId;

    @NotBlank(message = "{error.title.required}")
    @Size(max = 200, message = "{error.title.size}")
    private String title;

    @Size(max = 5000, message = "{error.description.size}")
    private String description;

    @Size(max = 500, message = "{error.fileUrl.size}")
    @Pattern(regexp = "^(https?://.+)?$", message = "{error.fileUrl.invalid}")
    private String fileUrl;

    @Size(max = 120)
    private String topic;

    private boolean published = true;

    private Timestamp createdAt;

    private boolean allStudents = true;
    private List<Long> recipientIds = new ArrayList<>();

    private List<MaterialAttachmentDTO> attachments = new ArrayList<>();
}




