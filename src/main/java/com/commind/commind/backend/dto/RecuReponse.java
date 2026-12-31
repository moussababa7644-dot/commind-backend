package com.commind.commind.backend.dto;

import com.commind.commind.backend.model.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tout ce qu'il faut pour afficher, imprimer ou partager le reçu d'une vente.
 * Un reçu n'est pas une facture réglementaire.
 */
public record RecuReponse(
        String nomCommerce,
        String villeCommerce,
        String telephoneCommerce,
        String numero,
        LocalDateTime dateVente,
        String nomClient,
        List<VenteReponse.LigneReponse> lignes,
        BigDecimal total,
        BigDecimal montantPaye,
        BigDecimal resteAPayer,
        StatutPaiement statut,
        List<VenteReponse.PaiementReponse> paiements
) {
}
