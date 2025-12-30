package org.example.service;

import org.example.service.error.BadRequestException;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

/**
 * Fonctions communes aux façades.
 */
public final class FacadeUtils {

	private FacadeUtils() {}

	public static @NonNull String requireNonBlank(@Nullable String value, String field) {
		if (value == null || value.isBlank()) {
			throw new BadRequestException(field + " must not be blank");
		}
		return value;
	}
}
