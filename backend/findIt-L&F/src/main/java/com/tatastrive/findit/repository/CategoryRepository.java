package com.tatastrive.findit.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tatastrive.findit.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByCategoryName(String categoryName);

    boolean existsByCategoryName(String categoryName);
}


