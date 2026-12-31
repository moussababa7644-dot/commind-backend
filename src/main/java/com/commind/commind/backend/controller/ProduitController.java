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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    // GET /produits                        -> produits actifs
    // GET /produits?inclureArchives=true   -> tous les produits
    @GetMapping
    public List<Produit> obtenirProduits(@RequestParam(defaultValue = "false") boolean inclureArchives) {
        return produitService.listerProduits(inclureArchives);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produit> rechercherProduit(@PathVariable Long id) {
        return produitService.trouverProduit(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Produit> ajouterProduit(@Valid @RequestBody Produit produit) {
        Produit cree = produitService.ajouterProduit(produit);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produit> modifierProduit(@PathVariable Long id,
                                                   @Valid @RequestBody Produit nouveauProduit) {
        return produitService.modifierProduit(id, nouveauProduit)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/archiver")
    public ResponseEntity<Produit> archiverProduit(@PathVariable Long id) {
        return produitService.changerStatut(id, false)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/reactiver")
    public ResponseEntity<Produit> reactiverProduit(@PathVariable Long id) {
        return produitService.changerStatut(id, true)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Supprime seulement un produit jamais vendu (sinon : erreur 400, il faut l'archiver)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerProduit(@PathVariable Long id) {
        if (produitService.supprimerProduit(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
