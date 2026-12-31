package com.commind.commind.backend.repository;

import com.commind.commind.backend.model.Vente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VenteRepository extends JpaRepository<Vente, Long> {

    // Les ventes les plus récentes en premier
    List<Vente> findAllByOrderByDateVenteDesc();

    // Les ventes rattachées à un client (pour le carnet de dettes)
    List<Vente> findByClientIsNotNull();
}
