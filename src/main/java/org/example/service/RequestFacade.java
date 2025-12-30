package org.example.service;

import java.util.List;

import org.example.dto.RequestDTO;

/**
 * Gestion des demandes et des transferts de matériel.
 */
public interface RequestFacade {

	/** @return rang de la demande (1 = premier, FIFO) */
	int createRequest(String offerId, String associationName);

	/** @return rang actuel (1 = premier) */
	int getRequestRank(String offerId, String associationName);

	void cancelRequest(String offerId, String associationName);

	List<RequestDTO> listRequestsForOffer(String offerId);

	/** Valide le transfert FIFO : seul le premier de la file active gagne. */
	void validateTransfer(String offerId, String associationName);
}
