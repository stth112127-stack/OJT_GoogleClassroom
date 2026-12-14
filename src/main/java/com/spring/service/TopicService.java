package com.spring.service;

import java.util.List;
import com.spring.dto.TopicDTO;

public interface TopicService {

    Long createTopic(TopicDTO dto, Long userId);

    List<TopicDTO> getTopicsByClassroomId(
            Long classroomId, Long userId);

    TopicDTO getTopicById(
            Long topicId, Long userId);

    void renameTopic(
            Long topicId, String topicName, Long userId);

    void deleteTopic(
            Long topicId, Long userId);
}