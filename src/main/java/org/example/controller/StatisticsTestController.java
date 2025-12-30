package org.example.controller;

import java.util.ArrayList;
import java.util.List;

import org.example.service.StatisticsFacade;
import org.example.service.error.NotFoundException;
import org.springframework.stereotype.Component;

@Component
public class StatisticsTestController {

	private final StatisticsFacade facade;

	public StatisticsTestController(StatisticsFacade facade) {
		this.facade = facade;
	}

	public List<TestResult> runTests(String runId, String assoDonneur, String assoReceveur, String assoReceveur2) {
		List<TestResult> results = new ArrayList<>();

		try {
			int posted = facade.getNbPostedOffers(assoDonneur);
			int won = facade.getNbWonOffers(assoReceveur);
			int won2 = facade.getNbWonOffers(assoReceveur2);
			boolean ok = posted >= 2 && won >= 1 && won2 >= 1;
			results.add(new TestResult("4.01 Statistiques - Vérification", ok, "Posté: " + posted + ", Gagné1: " + won + ", Gagné2: " + won2));
		} catch (Exception e) {
			results.add(new TestResult("4.01 Statistiques - Vérification", false, "Erreur: " + e.getMessage()));
		}

		try {
			facade.getNbPostedOffers("AssoInconnue_" + runId);
			results.add(new TestResult("4.02 Statistiques - Erreur association inconnue (posted)", false, "Aurait dû échouer"));
		} catch (NotFoundException e) {
			results.add(new TestResult("4.02 Statistiques - Erreur association inconnue (posted)", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("4.02 Statistiques - Erreur association inconnue (posted)", false, "Mauvaise exception"));
		}

		try {
			facade.getNbWonOffers("AssoInconnue_" + runId);
			results.add(new TestResult("4.03 Statistiques - Erreur association inconnue (won)", false, "Aurait dû échouer"));
		} catch (NotFoundException e) {
			results.add(new TestResult("4.03 Statistiques - Erreur association inconnue (won)", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("4.03 Statistiques - Erreur association inconnue (won)", false, "Mauvaise exception"));
		}

		return results;
	}
}
