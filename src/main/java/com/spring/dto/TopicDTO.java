package com.spring.dto;

import java.time.LocalDateTime;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class TopicDTO {

    private Long topicId;

    @NotNull
    private Long classroomId;

    @NotBlank(message = "Topic name is required")
    @Size(max = 120)
    private String topicName;

    private LocalDateTime createdAt;
}