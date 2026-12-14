package com.spring.service;

import com.spring.dto.UserDTO;

public interface UserService {

    boolean registerUser(UserDTO userDTO);

    UserDTO loginUser(String email, String password);

    UserDTO getUserById(Long userId);

    void updateProfile(Long userId, String fullName);

    void updateProfilePicture(Long userId, String picture);

    boolean changePassword(
        Long userId,
        String currentPassword,
        String newPassword
    );


    void updateNotification(Long userId, boolean enabled);
}




