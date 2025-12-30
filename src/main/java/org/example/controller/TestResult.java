package org.example.controller;

/**
 * Résultat d'un test individuel.
 */
public record TestResult(String name, boolean ok, String details) {
}
