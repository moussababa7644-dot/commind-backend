package com.commind.commind.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

@Entity
@Table(name = "produit")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du produit est obligatoire")
    @Column(nullable = false)
    private String nom;

    @NotBlank(message = "La catégorie est obligatoire")
    @Column(nullable = false)
    private String categorie;

    // Prix de vente
    @NotNull(message = "Le prix est obligatoire")
    @PositiveOrZero(message = "Le prix ne peut pas être négatif")
    @Column(nullable = false)
    private BigDecimal prix;

    // Unité de vente : pièce, sac, boîte, kg, litre...
    @NotBlank(message = "L'unité de vente est obligatoire")
    @Column(nullable = false, columnDefinition = "varchar(30) not null default 'pièce'")
    private String unite = "pièce";

    // Un produit archivé n'apparaît plus dans la liste et ne peut plus être vendu,
    // mais reste dans l'historique des ventes
    @Column(nullable = false, columnDefinition = "boolean not null default true")
    private Boolean actif = true;

    // Champs préparés pour la v2 (achats, stock, marges)
    @PositiveOrZero(message = "Le prix d'achat ne peut pas être négatif")
    private BigDecimal prixAchat;

    @PositiveOrZero(message = "La quantité en stock ne peut pas être négative")
    @Column(nullable = false)
    private Integer quantiteStock = 0;

    @PositiveOrZero(message = "Le seuil d'alerte ne peut pas être négatif")
    @Column(nullable = false)
    private Integer seuilAlerte = 5;

    public Produit() {
    }

    public Produit(String nom, String categorie, BigDecimal prix) {
        this.nom = nom;
        this.categorie = categorie;
        this.prix = prix;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public String getUnite() {
        return unite;
    }

    public void setUnite(String unite) {
        this.unite = unite;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(BigDecimal prixAchat) {
        this.prixAchat = prixAchat;
    }

    public Integer getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(Integer quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public Integer getSeuilAlerte() {
        return seuilAlerte;
    }

    public void setSeuilAlerte(Integer seuilAlerte) {
        this.seuilAlerte = seuilAlerte;
    }
}
