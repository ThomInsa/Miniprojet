package org.example.service;

/**
 * Statistiques sur les offres et transferts.
 */
public interface StatisticsFacade {

	int getNbPostedOffers(String associationName);

	int getNbWonOffers(String associationName);
}
