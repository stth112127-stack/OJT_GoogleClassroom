package com.spring.dto;

import java.io.Serializable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MaterialAttachmentDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long attachmentId;
    private String originalName;
}
