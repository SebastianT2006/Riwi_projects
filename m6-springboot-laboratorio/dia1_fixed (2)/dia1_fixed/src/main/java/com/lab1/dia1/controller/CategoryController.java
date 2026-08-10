package com.lab1.dia1.controller;
import com.lab1.dia1.model.Category;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private List<Category> categories = new ArrayList<>();
    private Long idCounter = 1L;

    @GetMapping
    public List<Category> getCategories() {
        return categories;
    }

    @PostMapping
    public Category agregarCategory(@RequestBody Category category) {
        category.setId(idCounter++);
        categories.add(category);
        return category;
    }

    @PutMapping("/{id}")
    public Category actualizarCategory(@PathVariable Long id, @RequestBody Category category) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId().equals(id)) {
                category.setId(id);
                categories.set(i, category);
                return category;
            }
        }
        return null;
    }

    @DeleteMapping("/{id}")
    public void eliminarCategory(@PathVariable Long id) {
        categories.removeIf(category -> category.getId().equals(id));
    }

}