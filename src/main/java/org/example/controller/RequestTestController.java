package org.example.controller;

import java.util.ArrayList;
import java.util.List;

import org.example.dto.OfferDTO;
import org.example.service.OfferFacade;
import org.example.service.RequestFacade;
import org.example.service.error.ConflictException;
import org.example.service.error.NotFoundException;
import org.springframework.stereotype.Component;

@Component
public class RequestTestController {

	private final RequestFacade facade;
	private final OfferFacade offerFacade;

	public RequestTestController(RequestFacade facade, OfferFacade offerFacade) {
		this.facade = facade;
		this.offerFacade = offerFacade;
	}

	public List<TestResult> runTests(String runId, String assoReceveur, String assoReceveur2,
			String offerId, String offerId2, String offerIdNoRequests) {
		List<TestResult> results = new ArrayList<>();

		try {
			if (offerId != null) {
				int rank = facade.createRequest(offerId, assoReceveur);
				results.add(new TestResult("3.01 Demandes - Création demande", rank == 1, "Rang: " + rank));
			} else {
				results.add(new TestResult("3.01 Demandes - Création demande", false, "Skipped"));
			}
		} catch (Exception e) {
			results.add(new TestResult("3.01 Demandes - Création demande", false, "Erreur: " + e.getMessage()));
		}

		try {
			if (offerId != null) {
				facade.createRequest(offerId, assoReceveur);
				results.add(new TestResult("3.02 Demandes - Erreur doublon demande", false, "Aurait dû échouer"));
			} else {
				results.add(new TestResult("3.02 Demandes - Erreur doublon demande", false, "Skipped"));
			}
		} catch (ConflictException e) {
			results.add(new TestResult("3.02 Demandes - Erreur doublon demande", true, "Conflict levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.02 Demandes - Erreur doublon demande", false, "Mauvaise exception"));
		}

		try {
			facade.createRequest("OffreInconnue_" + runId, assoReceveur);
			results.add(new TestResult("3.03 Demandes - Erreur offre inconnue", false, "Aurait dû échouer"));
		} catch (NotFoundException e) {
			results.add(new TestResult("3.03 Demandes - Erreur offre inconnue", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.03 Demandes - Erreur offre inconnue", false, "Mauvaise exception"));
		}

		try {
			if (offerId != null) {
				facade.createRequest(offerId, "AssoInconnue_" + runId);
				results.add(new TestResult("3.04 Demandes - Erreur association inconnue", false, "Aurait dû échouer"));
			} else {
				results.add(new TestResult("3.04 Demandes - Erreur association inconnue", false, "Skipped"));
			}
		} catch (NotFoundException e) {
			results.add(new TestResult("3.04 Demandes - Erreur association inconnue", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.04 Demandes - Erreur association inconnue", false, "Mauvaise exception"));
		}

		try {
			if (offerId != null) {
				int rank = facade.getRequestRank(offerId, assoReceveur);
				results.add(new TestResult("3.05 Demandes - Rang demande", true, "Rang: " + rank));
			} else {
				results.add(new TestResult("3.05 Demandes - Rang demande", false, "Skipped"));
			}
		} catch (Exception e) {
			results.add(new TestResult("3.05 Demandes - Rang demande", false, "Erreur: " + e.getMessage()));
		}

		try {
			if (offerId != null) {
				var requests = facade.listRequestsForOffer(offerId);
				boolean ok = !requests.isEmpty() && requests.getFirst().currentRank() == 1;
				results.add(new TestResult("3.06 Demandes - Liste des demandes", ok, "Nb: " + requests.size()));
			} else {
				results.add(new TestResult("3.06 Demandes - Liste des demandes", false, "Skipped"));
			}
		} catch (Exception e) {
			results.add(new TestResult("3.06 Demandes - Liste des demandes", false, "Erreur: " + e.getMessage()));
		}

		try {
			facade.listRequestsForOffer("OffreInconnue_" + runId);
			results.add(new TestResult("3.07 Demandes - Erreur liste offre inconnue", false, "Aurait dû échouer"));
		} catch (NotFoundException e) {
			results.add(new TestResult("3.07 Demandes - Erreur liste offre inconnue", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.07 Demandes - Erreur liste offre inconnue", false, "Mauvaise exception"));
		}

		try {
			if (offerId != null) {
				facade.getRequestRank(offerId, "Inconnue_" + runId);
				results.add(new TestResult("3.08 Demandes - Erreur rang inexistant", false, "Aurait dû échouer"));
			} else {
				results.add(new TestResult("3.08 Demandes - Erreur rang inexistant", false, "Skipped"));
			}
		} catch (NotFoundException e) {
			results.add(new TestResult("3.08 Demandes - Erreur rang inexistant", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.08 Demandes - Erreur rang inexistant", false, "Mauvaise exception"));
		}

		try {
			if (offerId != null) {
				facade.validateTransfer(offerId, assoReceveur2);
				results.add(new TestResult("3.09 Demandes - Erreur mauvais gagnant (FIFO)", false, "Aurait dû échouer"));
			} else {
				results.add(new TestResult("3.09 Demandes - Erreur mauvais gagnant (FIFO)", false, "Skipped"));
			}
		} catch (ConflictException e) {
			results.add(new TestResult("3.09 Demandes - Erreur mauvais gagnant (FIFO)", true, "Conflict levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.09 Demandes - Erreur mauvais gagnant (FIFO)", false, "Mauvaise exception"));
		}

		try {
			if (offerId != null) {
				facade.validateTransfer(offerId, assoReceveur);
				results.add(new TestResult("3.10 Demandes - Validation transfert", true, "Validé vers " + assoReceveur));
			} else {
				results.add(new TestResult("3.10 Demandes - Validation transfert", false, "Skipped"));
			}
		} catch (Exception e) {
			results.add(new TestResult("3.10 Demandes - Validation transfert", false, "Erreur: " + e.getMessage()));
		}

		try {
			if (offerIdNoRequests != null) {
				facade.validateTransfer(offerIdNoRequests, assoReceveur);
				results.add(new TestResult("3.11 Demandes - Erreur transfert sans demande", false, "Aurait dû échouer"));
			} else {
				results.add(new TestResult("3.11 Demandes - Erreur transfert sans demande", false, "Skipped"));
			}
		} catch (ConflictException e) {
			results.add(new TestResult("3.11 Demandes - Erreur transfert sans demande", true, "Conflict levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.11 Demandes - Erreur transfert sans demande", false, "Mauvaise exception"));
		}

		try {
			if (offerId != null) {
				facade.validateTransfer(offerId, assoReceveur);
				results.add(new TestResult("3.12 Demandes - Erreur double transfert", false, "Aurait dû échouer"));
			} else {
				results.add(new TestResult("3.12 Demandes - Erreur double transfert", false, "Skipped"));
			}
		} catch (ConflictException e) {
			results.add(new TestResult("3.12 Demandes - Erreur double transfert", true, "Conflict levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.12 Demandes - Erreur double transfert", false, "Mauvaise exception"));
		}

		try {
			if (offerId != null) {
				facade.createRequest(offerId, assoReceveur2);
				results.add(new TestResult("3.13 Demandes - Erreur demande sur offre non ouverte", false, "Aurait dû échouer"));
			} else {
				results.add(new TestResult("3.13 Demandes - Erreur demande sur offre non ouverte", false, "Skipped"));
			}
		} catch (ConflictException e) {
			results.add(new TestResult("3.13 Demandes - Erreur demande sur offre non ouverte", true, "Conflict levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.13 Demandes - Erreur demande sur offre non ouverte", false, "Mauvaise exception"));
		}

		try {
			if (offerId2 != null) {
				int r1 = facade.createRequest(offerId2, assoReceveur);
				int r2 = facade.createRequest(offerId2, assoReceveur2);
				facade.cancelRequest(offerId2, assoReceveur);
				int newRank = facade.getRequestRank(offerId2, assoReceveur2);
				facade.validateTransfer(offerId2, assoReceveur2);
				boolean ok = (r1 == 1 && r2 == 2 && newRank == 1);
				results.add(new TestResult("3.14 Demandes - Annulation + rang + transfert", ok, "r1=" + r1 + ", r2=" + r2 + ", après=" + newRank));
			} else {
				results.add(new TestResult("3.14 Demandes - Annulation + rang + transfert", false, "Skipped"));
			}
		} catch (Exception e) {
			results.add(new TestResult("3.14 Demandes - Annulation + rang + transfert", false, "Erreur: " + e.getMessage()));
		}

		try {
			List<OfferDTO> offers = offerFacade.listAllOffers();
			boolean has1 = offerId != null && offers.stream().anyMatch(o -> o.id().equals(offerId));
			boolean has2 = offerId2 != null && offers.stream().anyMatch(o -> o.id().equals(offerId2));
			results.add(new TestResult("3.15 Demandes - Offres transférées non listées", !has1 && !has2, "Total: " + offers.size()));
		} catch (Exception e) {
			results.add(new TestResult("3.15 Demandes - Offres transférées non listées", false, "Erreur: " + e.getMessage()));
		}

		try {
			if (offerIdNoRequests != null) {
				facade.cancelRequest(offerIdNoRequests, assoReceveur);
				results.add(new TestResult("3.16 Demandes - Erreur annulation inexistante", false, "Aurait dû échouer"));
			} else {
				results.add(new TestResult("3.16 Demandes - Erreur annulation inexistante", false, "Skipped"));
			}
		} catch (NotFoundException e) {
			results.add(new TestResult("3.16 Demandes - Erreur annulation inexistante", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("3.16 Demandes - Erreur annulation inexistante", false, "Mauvaise exception"));
		}

		return results;
	}
}
