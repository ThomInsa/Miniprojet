package org.example.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "requests")
public class Request {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "offer_id", nullable = false)
	private Offer offer;

	@ManyToOne(optional = false)
	@JoinColumn(name = "requester_association_id", nullable = false)
	private Association requesterAssociation;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private RequestStatus status = RequestStatus.ACTIVE;

	@Column(nullable = false)
	private Instant createdAt = Instant.now();

	protected Request() {}

	public Request(Offer offer, Association requesterAssociation) {
		this.offer = offer;
		this.requesterAssociation = requesterAssociation;
	}

	public Long getId() {
		return id;
	}

	public Offer getOffer() {
		return offer;
	}

	public Association getRequesterAssociation() {
		return requesterAssociation;
	}

	public RequestStatus getStatus() {
		return status;
	}

	public void setStatus(RequestStatus status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
