package com.commind.commind.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Ce que le serveur renvoie pour une vente (on ne renvoie jamais directement les entités JPA).
 */
public record VenteReponse(
        Long id,
        LocalDateTime dateVente,
        Long clientId,
        String nomClient,
        List<LigneReponse> lignes,
        BigDecimal total
) {
    public record LigneReponse(
            Long produitId,
            String nomProduit,
            Integer quantite,
            BigDecimal prixUnitaire,
            BigDecimal sousTotal
    ) {
    }
}
