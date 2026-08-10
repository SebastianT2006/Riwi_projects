package com.riwi.m2w1.repositories;

import com.riwi.m2w1.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para Category.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
