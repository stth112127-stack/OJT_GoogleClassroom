package com.spring.mapper;

import org.springframework.stereotype.Component;

import com.spring.dto.ClassroomDTO;
import com.spring.entity.Classroom;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ClassroomMapper {

    private final UserMapper userMapper;

    public Classroom toEntity(ClassroomDTO dto) {

        if (dto == null) {
            return null;
        }

        Classroom entity = new Classroom();

        entity.setClassroomId(dto.getClassroomId());
        entity.setClassName(trim(dto.getClassName()));
        entity.setSection(trim(dto.getSection()));
        entity.setSubject(trim(dto.getSubject()));
        entity.setRoom(trim(dto.getRoom()));
        entity.setClassCode(trim(dto.getClassCode()));

        return entity;
    }

    public ClassroomDTO toDto(Classroom entity) {

        if (entity == null) {
            return null;
        }

        ClassroomDTO dto = new ClassroomDTO();

        dto.setClassroomId(entity.getClassroomId());
        dto.setClassName(entity.getClassName());
        dto.setSection(entity.getSection());
        dto.setSubject(entity.getSubject());
        dto.setRoom(entity.getRoom());
        dto.setClassCode(entity.getClassCode());

        dto.setClassCodeEnabled(entity.isClassCodeEnabled());
        dto.setArchived(entity.isArchived());

        dto.setTeacher(userMapper.toDto(entity.getTeacher()));

        return dto;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}