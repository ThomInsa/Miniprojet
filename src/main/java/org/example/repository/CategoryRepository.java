package org.example.repository;

import java.util.Optional;

import org.example.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
	Optional<Category> findByName(String name);
	boolean existsByName(String name);
}
