package org.example.domain;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "offers")
public class Offer {
	@Id
	@Column(length = 36)
	private String id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "owner_association_id", nullable = false)
	private Association ownerAssociation;

	@Column(nullable = false, length = 1000)
	private String description;

	@ManyToMany
	@JoinTable(
			name = "offer_categories",
			joinColumns = @JoinColumn(name = "offer_id"),
			inverseJoinColumns = @JoinColumn(name = "category_id")
	)
	private Set<Category> categories = new HashSet<>();

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OfferStatus status = OfferStatus.OPEN;

	@Column(nullable = false)
	private Instant createdAt = Instant.now();

	protected Offer() {}

	public Offer(String id, Association ownerAssociation, String description, Set<Category> categories) {
		this.id = id;
		this.ownerAssociation = ownerAssociation;
		this.description = description;
		this.categories = categories;
	}

	public String getId() {
		return id;
	}

	public Association getOwnerAssociation() {
		return ownerAssociation;
	}

	public String getDescription() {
		return description;
	}

	public Set<Category> getCategories() {
		return categories;
	}

	public OfferStatus getStatus() {
		return status;
	}

	public void setStatus(OfferStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
