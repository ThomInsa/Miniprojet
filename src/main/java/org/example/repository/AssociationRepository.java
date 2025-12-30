package org.example.repository;

import java.util.Optional;

import org.example.domain.Association;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssociationRepository extends JpaRepository<Association, Long> {
	Optional<Association> findByName(String name);
	boolean existsByName(String name);
}
