package org.example.controller;

import java.util.ArrayList;
import java.util.List;

import org.example.service.AssociationFacade;
import org.example.service.error.BadRequestException;
import org.example.service.error.ConflictException;
import org.example.service.error.NotFoundException;
import org.springframework.stereotype.Component;

@Component
public class AssociationTestController {

	private final AssociationFacade facade;

	public AssociationTestController(AssociationFacade facade) {
		this.facade = facade;
	}

	public List<TestResult> runTests(String runId) {
		List<TestResult> results = new ArrayList<>();
		String assoDonneur = "Donneurs_" + runId;
		String assoReceveur = "Receveurs_" + runId;
		String assoReceveur2 = "Receveurs2_" + runId;

		try {
			facade.createAssociation(assoDonneur, "Alice");
			facade.createAssociation(assoReceveur, "Bob");
			facade.createAssociation(assoReceveur2, "Chloe");
			results.add(new TestResult("1.01 Associations - Création", true,
					"Succès pour " + assoDonneur + ", " + assoReceveur + " et " + assoReceveur2));
		} catch (Exception e) {
			results.add(new TestResult("1.01 Associations - Création", false, "Erreur: " + e.getMessage()));
		}

		try {
			facade.createAssociation(" ", "Quelquun");
			results.add(new TestResult("1.02 Associations - Erreur nom vide", false, "Aurait dû échouer"));
		} catch (BadRequestException e) {
			results.add(new TestResult("1.02 Associations - Erreur nom vide", true, "BadRequest levée"));
		} catch (Exception e) {
			results.add(new TestResult("1.02 Associations - Erreur nom vide", false, "Mauvaise exception: " + e.getClass().getSimpleName()));
		}

		try {
			facade.createAssociation(assoDonneur, "AutreContact");
			results.add(new TestResult("1.03 Associations - Erreur doublon", false, "Aurait dû échouer"));
		} catch (ConflictException e) {
			results.add(new TestResult("1.03 Associations - Erreur doublon", true, "Conflict levée"));
		} catch (Exception e) {
			results.add(new TestResult("1.03 Associations - Erreur doublon", false, "Mauvaise exception: " + e.getClass().getSimpleName()));
		}

		try {
			facade.addMember(assoDonneur, "Charlie");
			results.add(new TestResult("1.04 Associations - Ajout membre", true, "Charlie ajouté"));
		} catch (Exception e) {
			results.add(new TestResult("1.04 Associations - Ajout membre", false, "Erreur: " + e.getMessage()));
		}

		try {
			facade.addMember("AssoInconnue_" + runId, "X");
			results.add(new TestResult("1.05 Associations - Erreur asso inconnue (addMember)", false, "Aurait dû échouer"));
		} catch (NotFoundException e) {
			results.add(new TestResult("1.05 Associations - Erreur asso inconnue (addMember)", true, "NotFound levée"));
		} catch (Exception e) {
			results.add(new TestResult("1.05 Associations - Erreur asso inconnue (addMember)", false, "Mauvaise exception: " + e.getClass().getSimpleName()));
		}

		try {
			facade.addMember(assoDonneur, " ");
			results.add(new TestResult("1.06 Associations - Erreur nom membre vide", false, "Aurait dû échouer"));
		} catch (BadRequestException e) {
			results.add(new TestResult("1.06 Associations - Erreur nom membre vide", true, "BadRequest levée"));
		} catch (Exception e) {
			results.add(new TestResult("1.06 Associations - Erreur nom membre vide", false, "Mauvaise exception: " + e.getClass().getSimpleName()));
		}

		return results;
	}
}
