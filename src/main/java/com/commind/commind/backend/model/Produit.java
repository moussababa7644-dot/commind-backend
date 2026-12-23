package com.commind.commind.backend.model;

import java.math.BigDecimal;

public class Produit {

    private Long id;
    private String nom;
    private String categorie;
    private BigDecimal prix;

    public Produit() {
    }



    public Produit(Long id, String nom, String categorie, BigDecimal prix) {
        this.id = id;
        this.nom = nom;
        this.categorie = categorie;
        this.prix = prix;
    }

    //Attribut nom
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    //A categorie
    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    //A prix
    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    //Attribut id
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}

