package com.spring.repository;

import com.spring.entity.User;

/**
 * Persistence contract for User. Works with entities only.
 */
public interface UserRepository {

    void save(User user);

    User findById(Long userId);

    User findByEmail(String email);
}
