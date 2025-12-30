package org.example.service;

import java.util.List;

import org.example.dto.OfferDTO;

/**
 * Gestion des catégories et des offres de matériel.
 */
public interface OfferFacade {

	void createCategory(String categoryName);

	String postOffer(String associationName, String description, List<String> categories);

	List<OfferDTO> listAllOffers();

	List<OfferDTO> searchOffersByCategory(String category);
}
