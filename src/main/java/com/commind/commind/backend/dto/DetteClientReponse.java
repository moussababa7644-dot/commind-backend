package com.commind.commind.backend.dto;

import java.math.BigDecimal;

/**
 * Une ligne du carnet de dettes : ce qu'un client doit encore.
 */
public record DetteClientReponse(
        Long clientId,
        String nom,
        String telephone,
        int nombreVentesNonSoldees,
        BigDecimal totalAchats,
        BigDecimal totalPaye,
        BigDecimal resteDu
) {
}
