package com.tatastrive.findit.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tatastrive.findit.entity.Category;
import com.tatastrive.findit.exception.ResourceNotFoundException;
import com.tatastrive.findit.repository.CategoryRepository;


@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Add category
    public Category addCategory(Category category) {

        if (category.getCategoryName() == null ||
                category.getCategoryName().isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty");
        }

        String name = category.getCategoryName().trim();

        if (categoryRepository.existsByCategoryName(name)) {
            throw new IllegalArgumentException(
                    "Category already exists");
        }

        category.setCategoryName(name);

        return categoryRepository.save(category);
    }

    // Get all categories
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get category by ID
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));
    }

    // Update category
    public Category updateCategory(Long id, Category updatedCategory) {

        Category existing = getCategoryById(id);

        if (updatedCategory.getCategoryName() == null ||
                updatedCategory.getCategoryName().isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty");
        }

        String newName = updatedCategory.getCategoryName().trim();

        if (!existing.getCategoryName().equalsIgnoreCase(newName) &&
                categoryRepository.existsByCategoryName(newName)) {
            throw new IllegalArgumentException(
                    "Category already exists");
        }

        existing.setCategoryName(newName);

        return categoryRepository.save(existing);
    }

    // Delete category
    public void deleteCategory(Long id) {

        Category category = getCategoryById(id);

        if (category.getItems() != null &&
                !category.getItems().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete category containing items");
        }

        categoryRepository.delete(category);
    }
}

