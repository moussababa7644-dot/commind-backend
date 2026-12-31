package com.commind.commind.backend.service;

import com.commind.commind.backend.exception.RegleMetierException;
import com.commind.commind.backend.model.Produit;
import com.commind.commind.backend.repository.LigneVenteRepository;
import com.commind.commind.backend.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Logique métier des produits : le contrôleur reçoit les requêtes HTTP,
 * le service applique les règles, le repository parle à la base.
 */
@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final LigneVenteRepository ligneVenteRepository;

    public ProduitService(ProduitRepository produitRepository,
                          LigneVenteRepository ligneVenteRepository) {
        this.produitRepository = produitRepository;
        this.ligneVenteRepository = ligneVenteRepository;
    }

    public List<Produit> listerProduits(boolean inclureArchives) {
        return inclureArchives ? produitRepository.findAll() : produitRepository.findByActifTrue();
    }

    public Optional<Produit> trouverProduit(Long id) {
        return produitRepository.findById(id);
    }

    @Transactional
    public Produit ajouterProduit(Produit produit) {
        produit.setId(null); // l'id est toujours généré par la base
        produit.setActif(true);
        return produitRepository.save(produit);
    }

    @Transactional
    public Optional<Produit> modifierProduit(Long id, Produit nouveauProduit) {
        return produitRepository.findById(id).map(produit -> {
            produit.setNom(nouveauProduit.getNom());
            produit.setCategorie(nouveauProduit.getCategorie());
            produit.setUnite(nouveauProduit.getUnite());
            produit.setPrix(nouveauProduit.getPrix());
            produit.setPrixAchat(nouveauProduit.getPrixAchat());
            if (nouveauProduit.getQuantiteStock() != null) {
                produit.setQuantiteStock(nouveauProduit.getQuantiteStock());
            }
            if (nouveauProduit.getSeuilAlerte() != null) {
                produit.setSeuilAlerte(nouveauProduit.getSeuilAlerte());
            }
            return produitRepository.save(produit);
        });
    }

    @Transactional
    public Optional<Produit> changerStatut(Long id, boolean actif) {
        return produitRepository.findById(id).map(produit -> {
            produit.setActif(actif);
            return produitRepository.save(produit);
        });
    }

    /**
     * Supprime un produit jamais vendu. Un produit déjà vendu doit être archivé :
     * le supprimer casserait l'historique des ventes et des reçus.
     */
    @Transactional
    public boolean supprimerProduit(Long id) {
        if (!produitRepository.existsById(id)) {
            return false;
        }
        if (ligneVenteRepository.existsByProduitId(id)) {
            throw new RegleMetierException(
                    "Ce produit a déjà été vendu : il ne peut pas être supprimé, archivez-le à la place");
        }
        produitRepository.deleteById(id);
        return true;
    }
}
