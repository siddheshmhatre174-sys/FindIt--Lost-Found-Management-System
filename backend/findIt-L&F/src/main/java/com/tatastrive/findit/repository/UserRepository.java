package com.tatastrive.findit.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tatastrive.findit.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(com.tatastrive.findit.enums.Role role);

    long countByRoleAndActive(com.tatastrive.findit.enums.Role role, boolean active);
}

