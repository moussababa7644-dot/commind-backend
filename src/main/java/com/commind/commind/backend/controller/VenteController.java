package com.commind.commind.backend.controller;

import com.commind.commind.backend.dto.PaiementRequete;
import com.commind.commind.backend.dto.RecuReponse;
import com.commind.commind.backend.dto.VenteReponse;
import com.commind.commind.backend.dto.VenteRequete;
import com.commind.commind.backend.model.StatutPaiement;
import com.commind.commind.backend.service.VenteService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/ventes")
public class VenteController {

    private final VenteService venteService;

    public VenteController(VenteService venteService) {
        this.venteService = venteService;
    }

    // GET /ventes                                   -> toutes les ventes
    // GET /ventes?du=2026-12-01&au=2026-12-31         -> ventes d'une période
    // GET /ventes?statut=PARTIELLE  ou  ?clientId=1   -> autres filtres (cumulables)
    @GetMapping
    public List<VenteReponse> obtenirVentes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
            @RequestParam(required = false) StatutPaiement statut,
            @RequestParam(required = false) Long clientId) {
        return venteService.listerVentes(du, au, statut, clientId);
    }

    @GetMapping("/{id}/recu")
    public ResponseEntity<RecuReponse> recu(@PathVariable Long id) {
        return venteService.recu(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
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
