package org.example.repository;

import java.util.List;
import java.util.Optional;

import org.example.domain.Request;
import org.example.domain.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestRepository extends JpaRepository<Request, Long> {
	List<Request> findByOffer_IdOrderByCreatedAtAscIdAsc(String offerId);

	List<Request> findByOffer_IdAndStatusOrderByCreatedAtAscIdAsc(String offerId, RequestStatus status);

	Optional<Request> findByOffer_IdAndRequesterAssociation_NameAndStatus(String offerId, String associationName,
			RequestStatus status);

	boolean existsByOffer_IdAndRequesterAssociation_NameAndStatus(String offerId, String associationName, RequestStatus status);

	long countByRequesterAssociation_NameAndStatus(String associationName, RequestStatus status);
}
