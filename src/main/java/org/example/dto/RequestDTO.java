package org.example.dto;

import java.time.Instant;

public record RequestDTO(
		Long id,
		String offerId,
		String associationName,
		String status,
		Instant createdAt,
		Integer currentRank
) {}
