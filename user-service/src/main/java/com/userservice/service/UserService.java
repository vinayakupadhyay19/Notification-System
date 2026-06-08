package com.userservice.service;

import com.userservice.dto.CreateUserRequest;
import com.userservice.model.User;

import java.util.List;

/**
 * LLD Pattern: Interface Segregation Principle (ISP)
 * Defines a clean contract. Concrete implementations can vary independently.
 */
public interface UserService {
    User createUser(CreateUserRequest request);
    User getUserById(Long id);
    List<User> getAllUsers();
}
