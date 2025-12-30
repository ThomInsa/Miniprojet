package org.example.dto;

import java.util.List;

public record OfferDTO(
		String id,
		String associationName,
		String description,
		List<String> categories,
		String status
) {}
