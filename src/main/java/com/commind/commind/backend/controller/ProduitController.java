package com.commind.commind.backend.controller;

import com.commind.commind.backend.model.Produit;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import jakarta.validation.Valid;


@RestController
public class ProduitController {

    private final List<Produit> produits = new ArrayList<>();
    private long prochainId = 4L;
    public ProduitController() {

        produits.add(new Produit(
                1L, "Ciment", "Construction", new BigDecimal("5500")
        ));

        produits.add(new Produit(
                2L, "Peinture", "Construction", new BigDecimal("12000")
        ));

        produits.add(new Produit(
                3L, "Marteau", "Outillage", new BigDecimal("2500")
        ));
    }



    @GetMapping("/produits")
    public List<Produit> obtenirProduits() {
        return produits;
    }

    @PostMapping("/produits")
    public Produit ajouterProduit(@Valid @RequestBody Produit produit) {
        produit.setId(prochainId);
        prochainId++;
        produits.add(produit);
        return produit;
    }

    @GetMapping("/produits/{id}")
    public ResponseEntity<Produit> rechercherProduit(@PathVariable Long id) {

        for (Produit produit : produits) {

            if (id.equals(produit.getId())) {
                return ResponseEntity.ok(produit);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @PutMapping("/produits/{id}")
    public ResponseEntity<Produit> modifierProduit(@PathVariable Long id,
                                                   @Valid @RequestBody Produit nouveauProduit) {

        for (Produit produit : produits) {

            if (id.equals(produit.getId())) {
                produit.setNom(nouveauProduit.getNom());
                produit.setCategorie(nouveauProduit.getCategorie());
                produit.setPrix(nouveauProduit.getPrix());
                return ResponseEntity.ok(produit);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/produits/{id}")
    public ResponseEntity<Void> supprimerProduit(@PathVariable Long id) {

        for (Produit produit : produits) {

            if (id.equals(produit.getId())) {
                produits.remove(produit);
                return ResponseEntity.noContent().build();
            }
        }

        return ResponseEntity.notFound().build();
    }

}
