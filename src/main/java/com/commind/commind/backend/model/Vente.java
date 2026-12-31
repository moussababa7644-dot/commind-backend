package com.commind.commind.backend.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vente")
public class Vente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateVente;

    // Facultatif : une vente sans client = client de passage (comptoir)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    // Une vente contient plusieurs lignes ; elles sont enregistrées et supprimées avec elle
    @OneToMany(mappedBy = "vente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneVente> lignes = new ArrayList<>();

    // Une vente peut recevoir plusieurs paiements (avance, puis le reste...)
    @OneToMany(mappedBy = "vente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Paiement> paiements = new ArrayList<>();

    public Vente() {
    }

    public void ajouterPaiement(Paiement paiement) {
        paiement.setVente(this);
        paiements.add(paiement);
    }

    // Somme des paiements reçus : toujours calculée, jamais saisie
    public BigDecimal getMontantPaye() {
        return paiements.stream()
                .map(Paiement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Reste à payer = total - somme des paiements
    public BigDecimal getResteAPayer() {
        return total.subtract(getMontantPaye());
    }

    public StatutPaiement getStatut() {
        BigDecimal paye = getMontantPaye();
        if (paye.signum() == 0) {
            return total.signum() == 0 ? StatutPaiement.PAYEE : StatutPaiement.NON_PAYEE;
        }
        return getResteAPayer().signum() <= 0 ? StatutPaiement.PAYEE : StatutPaiement.PARTIELLE;
    }

    // Garde les deux côtés de la relation cohérents
    public void ajouterLigne(LigneVente ligne) {
        ligne.setVente(this);
        lignes.add(ligne);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDateVente() {
        return dateVente;
    }

    public void setDateVente(LocalDateTime dateVente) {
        this.dateVente = dateVente;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<LigneVente> getLignes() {
        return lignes;
    }

    public List<Paiement> getPaiements() {
        return paiements;
    }
}
