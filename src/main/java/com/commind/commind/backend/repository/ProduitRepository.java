package com.commind.commind.backend.repository;

import com.commind.commind.backend.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès à la table produit.
 * JpaRepository fournit déjà findAll, findById, save, deleteById, count...
 */
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    // Seulement les produits non archivés
    List<Produit> findByActifTrue();
}
