package com.spring.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.dto.UserDTO;
import com.spring.entity.User;
import com.spring.mapper.UserMapper;
import com.spring.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    // ==========================================
    // REGISTER USER
    // ==========================================

    @Override
    public boolean registerUser(UserDTO userDTO) {

        if (!isValidPassword(userDTO.getPassword())) {
            throw new IllegalArgumentException(
                "Password must contain at least 8 characters, " +
                "one uppercase letter, one lowercase letter " +
                "and one number."
            );
        }

        String email = trim(userDTO.getEmail());

        if (userRepository.findByEmail(email) != null) {
            return false;
        }

        User user = userMapper.toEntity(userDTO);
        user.setUserId(null);

        userRepository.save(user);

        return true;
    }

    // ==========================================
    // LOGIN USER
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public UserDTO loginUser(String email, String password) {

        User user = userRepository.findByEmail(trim(email));

        if (user == null ||
            !Objects.equals(user.getPassword(), password)) {

            return null;
        }

        return userMapper.toDto(user);
    }

    // ==========================================
    // GET USER BY ID
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long userId) {

        return userMapper.toDto(
            userRepository.findById(userId)
        );
    }

    // ==========================================
    // UPDATE PROFILE
    // ==========================================

    @Override
    public void updateProfile(Long userId, String fullName) {

        User user = requireUser(userId);

        fullName = trim(fullName);

        if (fullName == null ||
            fullName.length() < 2 ||
            fullName.length() > 100) {

            throw new IllegalArgumentException(
                "Invalid full name"
            );
        }

        user.setFullName(fullName);
    }

    // ==========================================
    // UPDATE PROFILE PICTURE
    // ==========================================

    @Override
    public void updateProfilePicture(
            Long userId, String picture) {

        User user = requireUser(userId);

        user.setProfilePicture(picture);
    }

    // ==========================================
    // CHANGE PASSWORD
    // ==========================================

    @Override
    public boolean changePassword(
            Long userId,
            String currentPassword,
            String newPassword) {

        User user = requireUser(userId);

        if (!Objects.equals(
                user.getPassword(), currentPassword)) {

            return false;
        }

        if (!isValidPassword(newPassword)) {

            return false;
        }

        user.setPassword(newPassword);

        return true;
    }

    // ==========================================
    // UPDATE NOTIFICATION
    // ==========================================

    @Override
    public void updateNotification(
            Long userId, boolean enabled) {

        User user = requireUser(userId);

        user.setNotificationEnabled(enabled);
    }

    // ==========================================
    // REQUIRE USER
    // ==========================================

    private User requireUser(Long userId) {

        User user = userRepository.findById(userId);

        if (user == null) {

            throw new IllegalArgumentException(
                "User not found"
            );
        }

        return user;
    }

    // ==========================================
    // TRIM STRING
    // ==========================================

    private String trim(String value) {

        return value == null ? null : value.trim();
    }

    // ==========================================
    // PASSWORD VALIDATION
    // ==========================================

    private boolean isValidPassword(String password) {

        return password != null
            && password.length() >= 8
            && password.length() <= 100
            && password.matches("(?s).*[A-Z].*")
            && password.matches("(?s).*[a-z].*")
            && password.matches("(?s).*[0-9].*");
    }
}




