package com.commind.commind.backend.controller;

import com.commind.commind.backend.dto.DetteClientReponse;
import com.commind.commind.backend.model.Client;
import com.commind.commind.backend.service.ClientService;
import com.commind.commind.backend.service.VenteService;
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
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final VenteService venteService;

    public ClientController(ClientService clientService, VenteService venteService) {
        this.clientService = clientService;
        this.venteService = venteService;
    }

    // GET /clients/dettes -> les clients qui doivent de l'argent, du plus gros montant au plus petit
    @GetMapping("/dettes")
    public List<DetteClientReponse> carnetDeDettes() {
        return venteService.carnetDeDettes();
    }

    // GET /clients            -> tous les clients
    // GET /clients?nom=amadou -> recherche par nom
    @GetMapping
    public List<Client> obtenirClients(@RequestParam(required = false) String nom) {
        return clientService.listerClients(nom);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> rechercherClient(@PathVariable Long id) {
        return clientService.trouverClient(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Client> ajouterClient(@Valid @RequestBody Client client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.ajouterClient(client));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> modifierClient(@PathVariable Long id,
                                                 @Valid @RequestBody Client nouveauClient) {
        return clientService.modifierClient(id, nouveauClient)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerClient(@PathVariable Long id) {
        if (clientService.supprimerClient(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
