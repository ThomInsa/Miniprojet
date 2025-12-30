package org.example.repository;

import java.util.List;

import org.example.domain.Offer;
import org.example.domain.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferRepository extends JpaRepository<Offer, String> {
	List<Offer> findAllByStatus(OfferStatus status);
	List<Offer> findDistinctByStatusAndCategories_Name(OfferStatus status, String categoryName);
	long countByOwnerAssociation_Name(String associationName);
}
