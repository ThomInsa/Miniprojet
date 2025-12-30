package org.example.service;

import static org.example.service.FacadeUtils.requireNonBlank;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.example.domain.Association;
import org.example.domain.Category;
import org.example.domain.Offer;
import org.example.domain.OfferStatus;
import org.example.dto.OfferDTO;
import org.example.repository.AssociationRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.OfferRepository;
import org.example.service.error.BadRequestException;
import org.example.service.error.ConflictException;
import org.example.service.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OfferFacadeJpa implements OfferFacade {

	private final AssociationRepository associationRepository;
	private final CategoryRepository categoryRepository;
	private final OfferRepository offerRepository;

	public OfferFacadeJpa(AssociationRepository associationRepository, CategoryRepository categoryRepository,
			OfferRepository offerRepository) {
		this.associationRepository = associationRepository;
		this.categoryRepository = categoryRepository;
		this.offerRepository = offerRepository;
	}

	@Override
	public void createCategory(String categoryName) {
		String catName = requireNonBlank(categoryName, "categoryName");
		if (categoryRepository.existsByName(catName)) {
			throw new ConflictException("Category already exists: " + catName);
		}
		categoryRepository.save(new Category(catName));
	}

	@Override
	public String postOffer(String associationName, String description, List<String> categories) {
		String assocName = requireNonBlank(associationName, "associationName");
		String desc = requireNonBlank(description, "description");
		if (categories == null || categories.isEmpty()) {
			throw new BadRequestException("categories must not be empty");
		}

		Association owner = associationRepository.findByName(assocName)
				.orElseThrow(() -> new NotFoundException("Unknown association: " + assocName));

		Set<Category> categoryEntities = new HashSet<>();
		for (String catNameStr : categories) {
			String catName = requireNonBlank(catNameStr, "categoryName");
			categoryEntities.add(categoryRepository.findByName(catName)
					.orElseThrow(() -> new NotFoundException("Unknown category: " + catName)));
		}

		String id = UUID.randomUUID().toString();
		offerRepository.save(new Offer(id, owner, desc, categoryEntities));
		return id;
	}

	@Override
	@Transactional(readOnly = true)
	public List<OfferDTO> listAllOffers() {
		return offerRepository.findAllByStatus(OfferStatus.OPEN).stream()
				.map(OfferFacadeJpa::toDto)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<OfferDTO> searchOffersByCategory(String category) {
		requireNonBlank(category, "category");
		return offerRepository.findDistinctByStatusAndCategories_Name(OfferStatus.OPEN, category).stream()
				.map(OfferFacadeJpa::toDto)
				.toList();
	}

	private static OfferDTO toDto(Offer offer) {
		return new OfferDTO(
				offer.getId(),
				offer.getOwnerAssociation().getName(),
				offer.getDescription(),
				offer.getCategories().stream().map(Category::getName).sorted().toList(),
				offer.getStatus().name());
	}
}
