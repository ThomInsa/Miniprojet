package org.example.service;

import static org.example.service.FacadeUtils.requireNonBlank;

import org.example.domain.Association;
import org.example.domain.Member;
import org.example.repository.AssociationRepository;
import org.example.service.error.ConflictException;
import org.example.service.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AssociationFacadeJpa implements AssociationFacade {

	private final AssociationRepository associationRepository;

	public AssociationFacadeJpa(AssociationRepository associationRepository) {
		this.associationRepository = associationRepository;
	}

	@Override
	public void createAssociation(String name, String contactName) {
		String assocName = requireNonBlank(name, "name");
		String contact = requireNonBlank(contactName, "contactName");
		if (associationRepository.existsByName(assocName)) {
			throw new ConflictException("Association already exists: " + assocName);
		}
		associationRepository.save(new Association(assocName, contact));
	}

	@Override
	public void addMember(String associationName, String memberName) {
		String assocName = requireNonBlank(associationName, "associationName");
		String member = requireNonBlank(memberName, "memberName");
		Association association = associationRepository.findByName(assocName)
				.orElseThrow(() -> new NotFoundException("Unknown association: " + assocName));
		association.getMembers().add(new Member(association, member));
	}
}
