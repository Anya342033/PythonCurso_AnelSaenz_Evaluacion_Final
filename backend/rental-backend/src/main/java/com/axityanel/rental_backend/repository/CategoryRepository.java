package com.axityanel.rental_backend.repository;

import com.axityanel.rental_backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
}
