package org.example.service;

import static org.example.service.FacadeUtils.requireNonBlank;

import java.util.ArrayList;
import java.util.List;

import org.example.domain.Association;
import org.example.domain.Offer;
import org.example.domain.OfferStatus;
import org.example.domain.Request;
import org.example.domain.RequestStatus;
import org.example.dto.RequestDTO;
import org.example.repository.AssociationRepository;
import org.example.repository.OfferRepository;
import org.example.repository.RequestRepository;
import org.example.service.error.ConflictException;
import org.example.service.error.NotFoundException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RequestFacadeJpa implements RequestFacade {

	private final AssociationRepository associationRepository;
	private final OfferRepository offerRepository;
	private final RequestRepository requestRepository;

	public RequestFacadeJpa(AssociationRepository associationRepository, OfferRepository offerRepository,
			RequestRepository requestRepository) {
		this.associationRepository = associationRepository;
		this.offerRepository = offerRepository;
		this.requestRepository = requestRepository;
	}

	@Override
	public int createRequest(String offerId, String associationName) {
		String oid = requireNonBlank(offerId, "offerId");
		String assocName = requireNonBlank(associationName, "associationName");

		Offer offer = findOpenOffer(oid);
		Association requester = associationRepository.findByName(assocName)
				.orElseThrow(() -> new NotFoundException("Unknown association: " + assocName));

		if (requestRepository.existsByOffer_IdAndRequesterAssociation_NameAndStatus(oid, assocName, RequestStatus.ACTIVE)) {
			throw new ConflictException("Request already exists for offer=" + oid + " association=" + assocName);
		}

		requestRepository.save(new Request(offer, requester));
		return findRank(oid, assocName);
	}

	@Override
	@Transactional(readOnly = true)
	public int getRequestRank(String offerId, String associationName) {
		String oid = requireNonBlank(offerId, "offerId");
		String assocName = requireNonBlank(associationName, "associationName");
		offerRepository.findById(oid).orElseThrow(() -> new NotFoundException("Unknown offer: " + oid));
		return findRank(oid, assocName);
	}

	@Override
	public void cancelRequest(String offerId, String associationName) {
		String oid = requireNonBlank(offerId, "offerId");
		String assocName = requireNonBlank(associationName, "associationName");
		Request request = requestRepository.findByOffer_IdAndRequesterAssociation_NameAndStatus(oid, assocName, RequestStatus.ACTIVE)
				.orElseThrow(() -> new NotFoundException("No ACTIVE request to cancel for offer=" + oid + " association=" + assocName));
		request.setStatus(RequestStatus.CANCELED);
	}

	@Override
	@Transactional(readOnly = true)
	public List<RequestDTO> listRequestsForOffer(String offerId) {
		String oid = requireNonBlank(offerId, "offerId");
		offerRepository.findById(oid).orElseThrow(() -> new NotFoundException("Unknown offer: " + oid));

		List<Request> all = requestRepository.findByOffer_IdOrderByCreatedAtAscIdAsc(oid);
		List<Request> active = requestRepository.findByOffer_IdAndStatusOrderByCreatedAtAscIdAsc(oid, RequestStatus.ACTIVE);

		List<RequestDTO> dtos = new ArrayList<>();
		for (Request r : all) {
			Integer rank = (r.getStatus() == RequestStatus.ACTIVE) ? indexOfId(active, r.getId()) + 1 : null;
			dtos.add(new RequestDTO(r.getId(), r.getOffer().getId(), r.getRequesterAssociation().getName(),
					r.getStatus().name(), r.getCreatedAt(), rank));
		}
		return dtos;
	}

	@Override
	public void validateTransfer(String offerId, String associationName) {
		String oid = requireNonBlank(offerId, "offerId");
		String assocName = requireNonBlank(associationName, "associationName");

		Offer offer = findOpenOffer(oid);
		List<Request> active = requestRepository.findByOffer_IdAndStatusOrderByCreatedAtAscIdAsc(oid, RequestStatus.ACTIVE);
		if (active.isEmpty()) {
			throw new ConflictException("No ACTIVE requests for offer: " + oid);
		}

		Request first = active.getFirst();
		if (!first.getRequesterAssociation().getName().equals(assocName)) {
			throw new ConflictException("First-come-first-served: expected winner=" + first.getRequesterAssociation().getName());
		}

		first.setStatus(RequestStatus.WON);
		for (int i = 1; i < active.size(); i++) {
			active.get(i).setStatus(RequestStatus.LOST);
		}
		offer.setStatus(OfferStatus.TRANSFERRED);
	}

	private Offer findOpenOffer(@NonNull String oid) {
		Offer offer = offerRepository.findById(oid).orElseThrow(() -> new NotFoundException("Unknown offer: " + oid));
		if (offer.getStatus() != OfferStatus.OPEN) {
			throw new ConflictException("Offer not open: " + oid);
		}
		return offer;
	}

	private int findRank(@NonNull String oid, @NonNull String assocName) {
		List<Request> active = requestRepository.findByOffer_IdAndStatusOrderByCreatedAtAscIdAsc(oid, RequestStatus.ACTIVE);
		for (int i = 0; i < active.size(); i++) {
			if (active.get(i).getRequesterAssociation().getName().equals(assocName)) {
				return i + 1;
			}
		}
		throw new NotFoundException("No ACTIVE request for offer=" + oid + " association=" + assocName);
	}

	private static int indexOfId(List<Request> list, Long id) {
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId().equals(id)) return i;
		}
		return -1;
	}
}
