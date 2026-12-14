package com.spring.service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.TopicDTO;
import com.spring.entity.Classroom;
import com.spring.entity.Topic;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.TopicRepository;

@Service
@Transactional
public class TopicServiceImpl implements TopicService {

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private SessionFactory sessionFactory;


    // ==========================================
    // 1. CREATE TOPIC
    // ==========================================

    @Override
    public Long createTopic(TopicDTO dto, Long userId) {

        Classroom classroom =
                getClassroom(dto.getClassroomId());

        checkTeacherPermission(classroom, userId);

        String topicName =
                validateTopicName(dto.getTopicName());

        if (topicRepository.existsByName(
                dto.getClassroomId(), topicName)) {

            throw new IllegalArgumentException(
                    "Topic name already exists.");
        }

        Topic topic = new Topic();

        topic.setClassroom(classroom);
        topic.setTopicName(topicName);

        return topicRepository.save(topic);
    }


    // ==========================================
    // 2. GET ALL TOPICS BY CLASSROOM
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<TopicDTO> getTopicsByClassroomId(
            Long classroomId, Long userId) {

        Classroom classroom = getClassroom(classroomId);

        checkClassroomAccess(classroom, userId);

        return topicRepository
                .findByClassroomId(classroomId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }


    // ==========================================
    // 3. GET TOPIC BY ID
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public TopicDTO getTopicById(
            Long topicId, Long userId) {

        Topic topic = getTopic(topicId);

        checkClassroomAccess(
                topic.getClassroom(), userId);

        return toDTO(topic);
    }


    // ==========================================
    // 4. RENAME TOPIC
    // ==========================================

    @Override
    public void renameTopic(
            Long topicId,
            String topicName,
            Long userId) {

        Topic topic = getTopic(topicId);

        Classroom classroom = topic.getClassroom();

        checkTeacherPermission(classroom, userId);

        String newName = validateTopicName(topicName);

        String oldName = topic.getTopicName();

        Long classroomId = classroom.getClassroomId();

        if (oldName.equals(newName)) {
            return;
        }

        if (!oldName.equalsIgnoreCase(newName)
                && topicRepository.existsByName(
                        classroomId, newName)) {

            throw new IllegalArgumentException(
                    "Topic name already exists.");
        }

        // Update existing assignment topic names

        sessionFactory.getCurrentSession()
                .createNativeQuery(
                    "UPDATE assignments "
                    + "SET topic = :newName "
                    + "WHERE classroom_id = :classroomId "
                    + "AND topic = :oldName")
                .setParameter("newName", newName)
                .setParameter("classroomId", classroomId)
                .setParameter("oldName", oldName)
                .executeUpdate();


        // Update existing material topic names

        sessionFactory.getCurrentSession()
                .createNativeQuery(
                    "UPDATE materials "
                    + "SET topic = :newName "
                    + "WHERE classroom_id = :classroomId "
                    + "AND topic = :oldName")
                .setParameter("newName", newName)
                .setParameter("classroomId", classroomId)
                .setParameter("oldName", oldName)
                .executeUpdate();


        topic.setTopicName(newName);

        topicRepository.update(topic);
    }


    // ==========================================
    // 5. DELETE TOPIC
    // ==========================================

    @Override
    public void deleteTopic(
            Long topicId, Long userId) {

        Topic topic = getTopic(topicId);

        Classroom classroom = topic.getClassroom();

        checkTeacherPermission(classroom, userId);

        Long classroomId = classroom.getClassroomId();

        String topicName = topic.getTopicName();


        // Move assignments to No topic

        sessionFactory.getCurrentSession()
                .createNativeQuery(
                    "UPDATE assignments "
                    + "SET topic = NULL "
                    + "WHERE classroom_id = :classroomId "
                    + "AND topic = :topicName")
                .setParameter("classroomId", classroomId)
                .setParameter("topicName", topicName)
                .executeUpdate();


        // Move materials to No topic

        sessionFactory.getCurrentSession()
                .createNativeQuery(
                    "UPDATE materials "
                    + "SET topic = NULL "
                    + "WHERE classroom_id = :classroomId "
                    + "AND topic = :topicName")
                .setParameter("classroomId", classroomId)
                .setParameter("topicName", topicName)
                .executeUpdate();


        // Delete topic only

        topicRepository.delete(topic);
    }


    // ==========================================
    // 6. FIND CLASSROOM
    // ==========================================

    private Classroom getClassroom(Long classroomId) {

        if (classroomId == null) {
            throw new IllegalArgumentException(
                    "Classroom ID is required.");
        }

        Classroom classroom =
                classroomRepository.findById(classroomId);

        if (classroom == null) {
            throw new IllegalArgumentException(
                    "Classroom not found.");
        }

        return classroom;
    }


    // ==========================================
    // 7. FIND TOPIC
    // ==========================================

    private Topic getTopic(Long topicId) {

        if (topicId == null) {
            throw new IllegalArgumentException(
                    "Topic ID is required.");
        }

        Topic topic = topicRepository.findById(topicId);

        if (topic == null) {
            throw new IllegalArgumentException(
                    "Topic not found.");
        }

        return topic;
    }


    // ==========================================
    // 8. TEACHER PERMISSION
    // ==========================================

    private void checkTeacherPermission(
            Classroom classroom, Long userId) {

        if (userId == null
                || classroom.getTeacher() == null
                || !Objects.equals(
                        classroom.getTeacher().getUserId(),
                        userId)) {

            throw new SecurityException(
                    "Only the classroom teacher "
                    + "can manage topics.");
        }
    }


    // ==========================================
    // 9. CLASSROOM ACCESS PERMISSION
    // ==========================================

    private void checkClassroomAccess(
            Classroom classroom, Long userId) {

        if (userId == null) {
            throw new SecurityException(
                    "Please login first.");
        }

        boolean isTeacher =
                classroom.getTeacher() != null
                && Objects.equals(
                    classroom.getTeacher().getUserId(),
                    userId);

        if (isTeacher) {
            return;
        }

        boolean isStudent =
                classroomRepository.isMember(
                        classroom.getClassroomId(),
                        userId);

        if (!isStudent) {
            throw new SecurityException(
                    "You cannot access this classroom.");
        }
    }


    // ==========================================
    // 10. VALIDATE TOPIC NAME
    // ==========================================

    private String validateTopicName(String topicName) {

        if (topicName == null
                || topicName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Topic name is required.");
        }

        String name = topicName.trim();

        if (name.length() > 120) {

            throw new IllegalArgumentException(
                    "Topic name must not exceed "
                    + "120 characters.");
        }

        return name;
    }


    // ==========================================
    // 11. ENTITY TO DTO
    // ==========================================

    private TopicDTO toDTO(Topic topic) {

        TopicDTO dto = new TopicDTO();

        dto.setTopicId(topic.getTopicId());

        dto.setClassroomId(
                topic.getClassroom().getClassroomId());

        dto.setTopicName(topic.getTopicName());

        dto.setCreatedAt(topic.getCreatedAt());

        return dto;
    }
}