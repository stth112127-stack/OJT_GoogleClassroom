package com.spring.mapper;

import org.springframework.stereotype.Component;

import com.spring.dto.UserDTO;
import com.spring.entity.User;

@Component
public class UserMapper {

    public User toEntity(UserDTO dto) {

        if (dto == null) {
            return null;
        }

        User entity = new User();

        entity.setUserId(dto.getUserId());
        entity.setFullName(trim(dto.getFullName()));
        entity.setEmail(trim(dto.getEmail()));
        entity.setPassword(dto.getPassword());

        return entity;
    }

    public UserDTO toDto(User entity) {

        if (entity == null) {
            return null;
        }

        UserDTO dto = new UserDTO();

        dto.setUserId(entity.getUserId());
        dto.setFullName(entity.getFullName());
        dto.setEmail(entity.getEmail());
        dto.setProfilePicture(entity.getProfilePicture());
        dto.setNotificationEnabled(
            entity.isNotificationEnabled()
        );

        return dto;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}