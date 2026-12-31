package com.commind.commind.backend.dto;

import com.commind.commind.backend.model.ModePaiement;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Exemple : {"montant": 15000, "mode": "ORANGE_MONEY"}
 * Modes possibles : ESPECES, ORANGE_MONEY, MOOV_MONEY, VIREMENT, AUTRE
 */
public record PaiementRequete(
        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être supérieur à 0")
        BigDecimal montant,

        @NotNull(message = "Le mode de paiement est obligatoire")
        ModePaiement mode
) {
}
