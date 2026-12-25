package com.commind.commind.backend.service;

import com.commind.commind.backend.dto.VenteReponse;
import com.commind.commind.backend.dto.VenteRequete;
import com.commind.commind.backend.exception.RegleMetierException;
import com.commind.commind.backend.model.Client;
import com.commind.commind.backend.model.LigneVente;
import com.commind.commind.backend.model.Produit;
import com.commind.commind.backend.model.Vente;
import com.commind.commind.backend.repository.ClientRepository;
import com.commind.commind.backend.repository.ProduitRepository;
import com.commind.commind.backend.repository.VenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VenteService {

    private final VenteRepository venteRepository;
    private final ProduitRepository produitRepository;
    private final ClientRepository clientRepository;

    public VenteService(VenteRepository venteRepository,
                        ProduitRepository produitRepository,
                        ClientRepository clientRepository) {
        this.venteRepository = venteRepository;
        this.produitRepository = produitRepository;
        this.clientRepository = clientRepository;
    }

    /**
     * Crée une vente. Tout se fait dans une seule transaction :
     * si une ligne pose problème (stock insuffisant...), rien n'est enregistré
     * et aucun stock n'est modifié.
     */
    @Transactional
    public VenteReponse creerVente(VenteRequete requete) {

        Vente vente = new Vente();
        vente.setDateVente(LocalDateTime.now());

        if (requete.clientId() != null) {
            Client client = clientRepository.findById(requete.clientId())
                    .orElseThrow(() -> new RegleMetierException(
                            "Client introuvable (id " + requete.clientId() + ")"));
            vente.setClient(client);
        }

        BigDecimal total = BigDecimal.ZERO;

        for (VenteRequete.LigneRequete ligneRequete : requete.lignes()) {

            Produit produit = produitRepository.findById(ligneRequete.produitId())
                    .orElseThrow(() -> new RegleMetierException(
                            "Produit introuvable (id " + ligneRequete.produitId() + ")"));

            int quantite = ligneRequete.quantite();

            if (produit.getQuantiteStock() < quantite) {
                throw new RegleMetierException("Stock insuffisant pour " + produit.getNom()
                        + " : " + produit.getQuantiteStock() + " en stock, " + quantite + " demandé(s)");
            }

            // La vente fait baisser le stock
            produit.setQuantiteStock(produit.getQuantiteStock() - quantite);

            // Le prix est celui du produit au moment de la vente
            LigneVente ligne = new LigneVente(produit, quantite, produit.getPrix());
            vente.ajouterLigne(ligne);

            total = total.add(ligne.getSousTotal());
        }

        vente.setTotal(total);

        return versReponse(venteRepository.save(vente));
    }

    @Transactional(readOnly = true)
    public List<VenteReponse> listerVentes() {
        return venteRepository.findAllByOrderByDateVenteDesc()
                .stream()
                .map(this::versReponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<VenteReponse> trouverVente(Long id) {
        return venteRepository.findById(id).map(this::versReponse);
    }

    // Convertit l'entité en réponse JSON simple
    private VenteReponse versReponse(Vente vente) {
        List<VenteReponse.LigneReponse> lignes = vente.getLignes().stream()
                .map(ligne -> new VenteReponse.LigneReponse(
                        ligne.getProduit().getId(),
                        ligne.getProduit().getNom(),
                        ligne.getQuantite(),
                        ligne.getPrixUnitaire(),
                        ligne.getSousTotal()))
                .toList();

        Client client = vente.getClient();

        return new VenteReponse(
                vente.getId(),
                vente.getDateVente(),
                client != null ? client.getId() : null,
                client != null ? client.getNom() : "Client de passage",
                lignes,
                vente.getTotal());
    }
}
