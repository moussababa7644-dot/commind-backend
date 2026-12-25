package com.commind.commind.backend.service;

import com.commind.commind.backend.model.Produit;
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

    public ProduitService(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    public List<Produit> listerProduits() {
        return produitRepository.findAll();
    }

    public Optional<Produit> trouverProduit(Long id) {
        return produitRepository.findById(id);
    }

    @Transactional
    public Produit ajouterProduit(Produit produit) {
        produit.setId(null); // l'id est toujours généré par la base
        return produitRepository.save(produit);
    }

    @Transactional
    public Optional<Produit> modifierProduit(Long id, Produit nouveauProduit) {
        return produitRepository.findById(id).map(produit -> {
            produit.setNom(nouveauProduit.getNom());
            produit.setCategorie(nouveauProduit.getCategorie());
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
    public boolean supprimerProduit(Long id) {
        if (!produitRepository.existsById(id)) {
            return false;
        }
        produitRepository.deleteById(id);
        return true;
    }
}
