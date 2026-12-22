package com.tatastrive.findit.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tatastrive.findit.entity.User;
import com.tatastrive.findit.enums.Role;
import com.tatastrive.findit.exception.ResourceNotFoundException;
import com.tatastrive.findit.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all users
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by ID
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with ID: " + id));
    }

    // Get user by email
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with email: " + email));
    }

    // Check whether email exists
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    // Admin: Get all registered users
    @Transactional(readOnly = true)
    public List<User> getAllRegisteredUsers() {
        return userRepository.findAll();
    }

    // Admin: Get a registered user by ID
    @Transactional(readOnly = true)
    public User getRegisteredUserById(Long id) {
        return getUserById(id);
    }

    // Admin: Deactivate a USER account
    public User deactivateUser(Long id, String adminEmail) {

        User user = getUserById(id);

        if (user.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new IllegalArgumentException(
                    "You cannot deactivate your own account.");
        }

        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException(
                    "ADMIN accounts cannot be deactivated through this API.");
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "This user account is already deactivated.");
        }

        user.setActive(false);

        return userRepository.save(user);
    }

    // Admin: Reactivate a USER account
    public User activateUser(Long id) {

        User user = getUserById(id);

        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException(
                    "This API is only for USER accounts.");
        }

        if (user.isActive()) {
            throw new IllegalArgumentException(
                    "This user account is already active.");
        }

        user.setActive(true);

        return userRepository.save(user);
    }
}
