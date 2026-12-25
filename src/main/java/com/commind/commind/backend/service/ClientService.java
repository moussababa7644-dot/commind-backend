package com.commind.commind.backend.service;

import com.commind.commind.backend.model.Client;
import com.commind.commind.backend.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> listerClients(String recherche) {
        if (recherche == null || recherche.isBlank()) {
            return clientRepository.findAll();
        }
        return clientRepository.findByNomContainingIgnoreCase(recherche.trim());
    }

    public Optional<Client> trouverClient(Long id) {
        return clientRepository.findById(id);
    }

    @Transactional
    public Client ajouterClient(Client client) {
        client.setId(null);
        return clientRepository.save(client);
    }

    @Transactional
    public Optional<Client> modifierClient(Long id, Client nouveauClient) {
        return clientRepository.findById(id).map(client -> {
            client.setNom(nouveauClient.getNom());
            client.setTelephone(nouveauClient.getTelephone());
            client.setAdresse(nouveauClient.getAdresse());
            return clientRepository.save(client);
        });
    }

    // Plus tard (avec les ventes) : un client qui a déjà acheté sera archivé au lieu d'être supprimé
    @Transactional
    public boolean supprimerClient(Long id) {
        if (!clientRepository.existsById(id)) {
            return false;
        }
        clientRepository.deleteById(id);
        return true;
    }
}
