package org.example.service;

/**
 * Gestion des associations et de leurs membres.
 */
public interface AssociationFacade {

	void createAssociation(String name, String contactName);

	void addMember(String associationName, String memberName);
}
