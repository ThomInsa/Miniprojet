package org.example;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.example.controller.AssociationTestController;
import org.example.controller.OfferTestController;
import org.example.controller.RequestTestController;
import org.example.controller.StatisticsTestController;
import org.example.controller.TestResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TestReportController {

	private final AssociationTestController associationTestController;
	private final OfferTestController offerTestController;
	private final RequestTestController requestTestController;
	private final StatisticsTestController statisticsTestController;

	public TestReportController(
			AssociationTestController associationTestController,
			OfferTestController offerTestController,
			RequestTestController requestTestController,
			StatisticsTestController statisticsTestController) {
		this.associationTestController = associationTestController;
		this.offerTestController = offerTestController;
		this.requestTestController = requestTestController;
		this.statisticsTestController = statisticsTestController;
	}

	/**
	 * Exécute tous les tests de toutes les façades
	 * et retourne une page web récapitulative.
	 */
	@GetMapping(value = "/")
	public String index(Model model) {
		// Identifiant unique pour ce run de tests
		String runId = UUID.randomUUID().toString().substring(0, 5);

		// Noms des associations de test
		String assoDonneur = "Donneurs_" + runId;
		String assoReceveur = "Receveurs_" + runId;
		String assoReceveur2 = "Receveurs2_" + runId;

		// Liste consolidée des résultats
		List<TestResult> results = new ArrayList<>();

		// ===== Tests AssociationFacade =====
		var associationResults = associationTestController.runTests(runId);
		results.addAll(associationResults);

		// ===== Tests OfferFacade =====
		var offerTestResult = offerTestController.runTests(runId, assoDonneur);
		results.addAll(offerTestResult.results());

		// Récupérer les IDs d'offres créés
		String offerId = offerTestResult.offerId();
		String offerId2 = offerTestResult.offerId2();
		String offerIdNoRequests = offerTestResult.offerIdNoRequests();

		// ===== Tests RequestFacade =====
		var requestResults = requestTestController.runTests(
				runId, assoReceveur, assoReceveur2, offerId, offerId2, offerIdNoRequests);
		results.addAll(requestResults);

		// ===== Tests StatisticsFacade =====
		var statsResults = statisticsTestController.runTests(runId, assoDonneur, assoReceveur, assoReceveur2);
		results.addAll(statsResults);

		// Statistiques finales
		long okCount = results.stream().filter(TestResult::ok).count();
		long koCount = results.size() - okCount;

		model.addAttribute("generatedTime", ZonedDateTime.now());
		model.addAttribute("results", results);
		model.addAttribute("totalCount", results.size());
		model.addAttribute("okCount", okCount);
		model.addAttribute("koCount", koCount);

		return "test-report";
	}
}
