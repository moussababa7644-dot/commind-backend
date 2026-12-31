package com.commind.commind.backend.repository;

import com.commind.commind.backend.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    // Les paiements reçus pendant une période (pour l'encaissé du jour)
    List<Paiement> findByDatePaiementBetween(LocalDateTime debut, LocalDateTime fin);
}
