package com.commind.commind.backend.dto;

import com.commind.commind.backend.model.ModePaiement;
import com.commind.commind.backend.model.StatutPaiement;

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
        BigDecimal total,
        BigDecimal montantPaye,
        BigDecimal resteAPayer,
        StatutPaiement statut,
        List<PaiementReponse> paiements
) {
    public record LigneReponse(
            Long produitId,
            String nomProduit,
            String unite,
            Integer quantite,
            BigDecimal prixUnitaire,
            BigDecimal sousTotal
    ) {
    }

    public record PaiementReponse(
            Long id,
            LocalDateTime datePaiement,
            BigDecimal montant,
            ModePaiement mode
    ) {
    }
}
