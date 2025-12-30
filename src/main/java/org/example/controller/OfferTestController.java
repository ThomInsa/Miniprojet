package org.example.controller;

import java.util.ArrayList;
import java.util.List;

import org.example.dto.OfferDTO;
import org.example.service.OfferFacade;
import org.example.service.error.BadRequestException;
import org.example.service.error.ConflictException;
import org.example.service.error.NotFoundException;
import org.springframework.stereotype.Component;

@Component
public class OfferTestController {

	private final OfferFacade facade;

	public OfferTestController(OfferFacade facade) {
		this.facade = facade;
	}

	public OfferTestResult runTests(String runId, String assoDonneur) {
		List<TestResult> results = new ArrayList<>();
		String cat1 = "Meubles_" + runId;
		String cat2 = "Divers_" + runId;
		String offerId = null;
		String offerId2 = null;
		String offerIdNoRequests = null;

		try {
			facade.createCategory(cat1);
			facade.createCategory(cat2);
			results.add(new TestResult("2.01 Offres - Création catégories", true, cat1 + " et " + cat2 + " créées"));
		} catch (Exception e) {
			results.add(new TestResult("2.01 Offres - Création catégories", false, "Erreur: " + e.getMessage()));
		}

		try {
			facade.createCategory(cat1);
			results.add(new TestResult("2.02 Offres - Erreur doublon catégorie", false, "Aurait dû échouer"));
		} catch (ConflictException e) {
			results.add(new TestResult("2.02 Offres - Erreur doublon catégorie", true, "Conflict levée"));
		} catch (Exception e) {
			results.add(new TestResult("2.02 Offres - Erreur doublon catégorie", false, "Mauvaise exception"));
		}

		try {
			offerId = facade.postOffer(assoDonneur, "Vieux Canapé", List.of(cat1));
			results.add(new TestResult("2.03 Offres - Dépôt offre", offerId != null && !offerId.isBlank(), "ID: " + offerId));
		} catch (Exception e) {
			results.add(new TestResult("2.03 Offres - Dépôt offre", false, "Erreur: " + e.getMessage()));
		}

		try {
			offerId2 = facade.postOffer(assoDonneur, "Lots divers", List.of(cat1, cat2));
			results.add(new TestResult("2.04 Offres - Dépôt offre multi-catégories", offerId2 != null, "ID: " + offerId2));
		} catch (Exception e) {
			results.add(new TestResult("2.04 Offres - Dépôt offre multi-catégories", false, "Erreur: " + e.getMessage()));
		}

		try {
			facade.postOffer(assoDonneur, "Invalide", List.of("Inconnue_" + runId));
			results.add(new TestResult("2.05 Offres - Erreur catégorie inconnue", false, "Aurait dû échouer"));
		} catch (NotFoundException e) {
			results.add(new TestResult("2.05 Offres - Erreur catégorie inconnue", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("2.05 Offres - Erreur catégorie inconnue", false, "Mauvaise exception"));
		}

		try {
			facade.postOffer(assoDonneur, "Invalide", List.of());
			results.add(new TestResult("2.06 Offres - Erreur catégories vides", false, "Aurait dû échouer"));
		} catch (BadRequestException e) {
			results.add(new TestResult("2.06 Offres - Erreur catégories vides", true, "BadRequest levée"));
		} catch (Exception e) {
			results.add(new TestResult("2.06 Offres - Erreur catégories vides", false, "Mauvaise exception"));
		}

		try {
			facade.postOffer("AssoInconnue_" + runId, "Invalide", List.of(cat1));
			results.add(new TestResult("2.07 Offres - Erreur association inconnue", false, "Aurait dû échouer"));
		} catch (NotFoundException e) {
			results.add(new TestResult("2.07 Offres - Erreur association inconnue", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("2.07 Offres - Erreur association inconnue", false, "Mauvaise exception"));
		}

		try {
			offerIdNoRequests = facade.postOffer(assoDonneur, "Offre sans demande", List.of(cat2));
			results.add(new TestResult("2.08 Offres - Dépôt offre sans demande", offerIdNoRequests != null, "ID: " + offerIdNoRequests));
		} catch (Exception e) {
			results.add(new TestResult("2.08 Offres - Dépôt offre sans demande", false, "Erreur: " + e.getMessage()));
		}

		try {
			List<OfferDTO> offers = facade.listAllOffers();
			final String oid1 = offerId, oid2 = offerId2;
			boolean found1 = oid1 != null && offers.stream().anyMatch(o -> o.id().equals(oid1));
			boolean found2 = oid2 != null && offers.stream().anyMatch(o -> o.id().equals(oid2));
			results.add(new TestResult("2.09 Offres - Liste des offres ouvertes", (oid1 == null || found1) && (oid2 == null || found2),
					"offer1=" + found1 + ", offer2=" + found2 + ", total=" + offers.size()));
		} catch (Exception e) {
			results.add(new TestResult("2.09 Offres - Liste des offres ouvertes", false, "Erreur: " + e.getMessage()));
		}

		try {
			List<OfferDTO> offers = facade.searchOffersByCategory(cat1);
			final String oid = offerId;
			boolean found = oid != null && offers.stream().anyMatch(o -> o.id().equals(oid));
			results.add(new TestResult("2.10 Offres - Recherche par catégorie", found, "Trouvée dans " + cat1));
		} catch (Exception e) {
			results.add(new TestResult("2.10 Offres - Recherche par catégorie", false, "Erreur: " + e.getMessage()));
		}

		try {
			facade.searchOffersByCategory(" ");
			results.add(new TestResult("2.11 Offres - Erreur recherche catégorie vide", false, "Aurait dû échouer"));
		} catch (BadRequestException e) {
			results.add(new TestResult("2.11 Offres - Erreur recherche catégorie vide", true, "BadRequest levée"));
		} catch (Exception e) {
			results.add(new TestResult("2.11 Offres - Erreur recherche catégorie vide", false, "Mauvaise exception"));
		}

		return new OfferTestResult(results, offerId, offerId2, offerIdNoRequests);
	}

	public record OfferTestResult(List<TestResult> results, String offerId, String offerId2, String offerIdNoRequests) {}
}
