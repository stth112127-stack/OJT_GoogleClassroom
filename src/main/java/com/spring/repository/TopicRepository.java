package com.spring.repository;

import java.util.List;
import com.spring.entity.Topic;

public interface TopicRepository {

    Long save(Topic topic);

    Topic findById(Long topicId);

    List<Topic> findByClassroomId(Long classroomId);

    boolean existsByName(Long classroomId, String topicName);

    void update(Topic topic);

    void delete(Topic topic);
}