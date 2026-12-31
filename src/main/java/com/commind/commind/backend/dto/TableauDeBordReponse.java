package com.commind.commind.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Les chiffres de l'accueil. Ce n'est pas une comptabilité :
 * "ventes du jour" (ce qui a été vendu) est différent de "encaissé du jour" (l'argent reçu).
 */
public record TableauDeBordReponse(
        LocalDate date,
        BigDecimal ventesDuJour,
        int nombreVentesDuJour,
        BigDecimal encaisseDuJour,
        Map<String, BigDecimal> encaisseParMode,
        BigDecimal resteARecevoir,
        int nombreClientsDebiteurs,
        List<ProduitStockFaible> stockFaible,
        List<ProduitVendu> topProduitsSemaine
) {
    public record ProduitStockFaible(Long produitId, String nom, Integer quantiteStock, Integer seuilAlerte) {
    }

    public record ProduitVendu(Long produitId, String nom, String unite, int quantiteVendue) {
    }
}
