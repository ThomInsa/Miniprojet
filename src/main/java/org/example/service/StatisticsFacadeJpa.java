package org.example.service;

import static org.example.service.FacadeUtils.requireNonBlank;

import org.example.domain.RequestStatus;
import org.example.repository.AssociationRepository;
import org.example.repository.OfferRepository;
import org.example.repository.RequestRepository;
import org.example.service.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StatisticsFacadeJpa implements StatisticsFacade {

	private final AssociationRepository associationRepository;
	private final OfferRepository offerRepository;
	private final RequestRepository requestRepository;

	public StatisticsFacadeJpa(AssociationRepository associationRepository, OfferRepository offerRepository,
			RequestRepository requestRepository) {
		this.associationRepository = associationRepository;
		this.offerRepository = offerRepository;
		this.requestRepository = requestRepository;
	}

	@Override
	public int getNbPostedOffers(String associationName) {
		String assocName = requireNonBlank(associationName, "associationName");
		checkAssociationExists(assocName);
		return Math.toIntExact(offerRepository.countByOwnerAssociation_Name(assocName));
	}

	@Override
	public int getNbWonOffers(String associationName) {
		String assocName = requireNonBlank(associationName, "associationName");
		checkAssociationExists(assocName);
		return Math.toIntExact(requestRepository.countByRequesterAssociation_NameAndStatus(assocName, RequestStatus.WON));
	}

	private void checkAssociationExists(String name) {
		if (!associationRepository.existsByName(name)) {
			throw new NotFoundException("Unknown association: " + name);
		}
	}
}
