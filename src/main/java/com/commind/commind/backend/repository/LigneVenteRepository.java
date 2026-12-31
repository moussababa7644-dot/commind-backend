package com.commind.commind.backend.repository;

import com.commind.commind.backend.model.LigneVente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneVenteRepository extends JpaRepository<LigneVente, Long> {

    // Le produit apparaît-il dans au moins une vente ?
    boolean existsByProduitId(Long produitId);
}
