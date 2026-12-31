package com.commind.commind.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * Ce que le frontend envoie pour créer une vente.
 * Exemple : {"clientId": 1, "lignes": [{"produitId": 1, "quantite": 10}],
 *            "paiement": {"montant": 20000, "mode": "ESPECES"}}
 * Le prix n'est PAS envoyé : le serveur prend le prix du produit en base.
 * Le paiement est facultatif (vente à crédit).
 */
public record VenteRequete(
        Long clientId,

        @NotEmpty(message = "Une vente doit contenir au moins un produit")
        List<@Valid LigneRequete> lignes,

        @Valid
        PaiementRequete paiement
) {
    public record LigneRequete(
            @NotNull(message = "Le produit est obligatoire")
            Long produitId,

            @NotNull(message = "La quantité est obligatoire")
            @Positive(message = "La quantité doit être supérieure à 0")
            Integer quantite
    ) {
    }
}
