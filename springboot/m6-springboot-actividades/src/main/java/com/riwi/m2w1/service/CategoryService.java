package com.riwi.m2w1.service;

import com.riwi.m2w1.exceptions.ResourceNotFoundException;
import com.riwi.m2w1.models.Category;
import com.riwi.m2w1.repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio para Category.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría con ID " + id + " no encontrada"));
    }

    public Category create(Category category) {
        category.setId(null);
        return categoryRepository.save(category);
    }
}
