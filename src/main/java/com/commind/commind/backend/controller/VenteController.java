package com.commind.commind.backend.controller;

import com.commind.commind.backend.dto.PaiementRequete;
import com.commind.commind.backend.dto.VenteReponse;
import com.commind.commind.backend.dto.VenteRequete;
import com.commind.commind.backend.service.VenteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ventes")
public class VenteController {

    private final VenteService venteService;

    public VenteController(VenteService venteService) {
        this.venteService = venteService;
    }

    @GetMapping
    public List<VenteReponse> obtenirVentes() {
        return venteService.listerVentes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<VenteReponse> rechercherVente(@PathVariable Long id) {
        return venteService.trouverVente(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<VenteReponse> creerVente(@Valid @RequestBody VenteRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(venteService.creerVente(requete));
    }

    // POST /ventes/{id}/paiements  {"montant": 10000, "mode": "ESPECES"}
    @PostMapping("/{id}/paiements")
    public ResponseEntity<VenteReponse> ajouterPaiement(@PathVariable Long id,
                                                        @Valid @RequestBody PaiementRequete requete) {
        return venteService.ajouterPaiement(id, requete)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
