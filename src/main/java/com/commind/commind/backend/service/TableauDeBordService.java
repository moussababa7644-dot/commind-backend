package com.commind.commind.backend.service;

import com.commind.commind.backend.dto.TableauDeBordReponse;
import com.commind.commind.backend.model.LigneVente;
import com.commind.commind.backend.model.ModePaiement;
import com.commind.commind.backend.model.Paiement;
import com.commind.commind.backend.model.Produit;
import com.commind.commind.backend.model.Vente;
import com.commind.commind.backend.repository.PaiementRepository;
import com.commind.commind.backend.repository.ProduitRepository;
import com.commind.commind.backend.repository.VenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TableauDeBordService {

    private final VenteRepository venteRepository;
    private final PaiementRepository paiementRepository;
    private final ProduitRepository produitRepository;
    private final VenteService venteService;

    public TableauDeBordService(VenteRepository venteRepository,
                                PaiementRepository paiementRepository,
                                ProduitRepository produitRepository,
                                VenteService venteService) {
        this.venteRepository = venteRepository;
        this.paiementRepository = paiementRepository;
        this.produitRepository = produitRepository;
        this.venteService = venteService;
    }

    @Transactional(readOnly = true)
    public TableauDeBordReponse calculer() {

        LocalDate aujourdhui = LocalDate.now();
        LocalDateTime debutJour = aujourdhui.atStartOfDay();
        LocalDateTime finJour = aujourdhui.atTime(LocalTime.MAX);

        // 1. Ventes du jour (ce qui a été vendu, payé ou non)
        List<Vente> ventesDuJour = venteRepository.findByDateVenteBetweenOrderByDateVenteDesc(debutJour, finJour);
        BigDecimal montantVentesDuJour = ventesDuJour.stream()
                .map(Vente::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. Encaissé du jour (l'argent réellement reçu aujourd'hui, même pour une vente plus ancienne)
        Map<String, BigDecimal> encaisseParMode = new LinkedHashMap<>();
        for (ModePaiement mode : ModePaiement.values()) {
            encaisseParMode.put(mode.name(), BigDecimal.ZERO);
        }
        BigDecimal encaisseDuJour = BigDecimal.ZERO;
        for (Paiement paiement : paiementRepository.findByDatePaiementBetween(debutJour, finJour)) {
            encaisseDuJour = encaisseDuJour.add(paiement.getMontant());
            encaisseParMode.merge(paiement.getMode().name(), paiement.getMontant(), BigDecimal::add);
        }

        // 3. Reste à recevoir : tout ce que les clients doivent encore
        var dettes = venteService.carnetDeDettes();
        BigDecimal resteARecevoir = dettes.stream()
                .map(d -> d.resteDu())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4. Produits en stock faible (actifs, quantité <= seuil)
        List<TableauDeBordReponse.ProduitStockFaible> stockFaible = produitRepository.findByActifTrue().stream()
                .filter(p -> p.getQuantiteStock() <= p.getSeuilAlerte())
                .sorted(Comparator.comparing(Produit::getQuantiteStock))
                .map(p -> new TableauDeBordReponse.ProduitStockFaible(
                        p.getId(), p.getNom(), p.getQuantiteStock(), p.getSeuilAlerte()))
                .toList();

        // 5. Les 5 produits les plus vendus sur les 7 derniers jours
        Map<Long, TableauDeBordReponse.ProduitVendu> quantites = new LinkedHashMap<>();
        for (Vente vente : venteRepository.findByDateVenteBetweenOrderByDateVenteDesc(
                aujourdhui.minusDays(6).atStartOfDay(), finJour)) {
            for (LigneVente ligne : vente.getLignes()) {
                Produit produit = ligne.getProduit();
                quantites.merge(produit.getId(),
                        new TableauDeBordReponse.ProduitVendu(produit.getId(), produit.getNom(), produit.getUnite(), ligne.getQuantite()),
                        (a, b) -> new TableauDeBordReponse.ProduitVendu(a.produitId(), a.nom(), a.unite(),
                                a.quantiteVendue() + b.quantiteVendue()));
            }
        }
        List<TableauDeBordReponse.ProduitVendu> top = quantites.values().stream()
                .sorted(Comparator.comparingInt(TableauDeBordReponse.ProduitVendu::quantiteVendue).reversed())
                .limit(5)
                .toList();

        return new TableauDeBordReponse(
                aujourdhui,
                montantVentesDuJour,
                ventesDuJour.size(),
                encaisseDuJour,
                encaisseParMode,
                resteARecevoir,
                dettes.size(),
                stockFaible,
                top);
    }
}
