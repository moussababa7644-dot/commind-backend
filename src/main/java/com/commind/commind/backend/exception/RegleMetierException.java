package com.commind.commind.backend.exception;

/**
 * Une règle de gestion n'est pas respectée (stock insuffisant, produit inconnu...).
 * Renvoie une erreur 400 avec le message.
 */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
