package com.commind.commind.backend.controller;

import com.commind.commind.backend.model.Produit;
import com.commind.commind.backend.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping("/produits")
    public List<Produit> obtenirProduits() {
        return produitService.listerProduits();
    }

    @GetMapping("/produits/{id}")
    public ResponseEntity<Produit> rechercherProduit(@PathVariable Long id) {
        return produitService.trouverProduit(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/produits")
    public ResponseEntity<Produit> ajouterProduit(@Valid @RequestBody Produit produit) {
        Produit cree = produitService.ajouterProduit(produit);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @PutMapping("/produits/{id}")
    public ResponseEntity<Produit> modifierProduit(@PathVariable Long id,
                                                   @Valid @RequestBody Produit nouveauProduit) {
        return produitService.modifierProduit(id, nouveauProduit)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/produits/{id}")
    public ResponseEntity<Void> supprimerProduit(@PathVariable Long id) {
        if (produitService.supprimerProduit(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
