package com.commind.commind.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "paiement")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vente_id", nullable = false)
    private Vente vente;

    @Column(nullable = false)
    private LocalDateTime datePaiement;

    @Column(nullable = false)
    private BigDecimal montant;

    // Stocké en texte (ESPECES, ORANGE_MONEY...) pour rester lisible dans la base
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModePaiement mode;

    public Paiement() {
    }

    public Paiement(BigDecimal montant, ModePaiement mode, LocalDateTime datePaiement) {
        this.montant = montant;
        this.mode = mode;
        this.datePaiement = datePaiement;
    }

    public Long getId() {
        return id;
    }

    public Vente getVente() {
        return vente;
    }

    public void setVente(Vente vente) {
        this.vente = vente;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public ModePaiement getMode() {
        return mode;
    }
}
