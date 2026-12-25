package com.commind.commind.backend.config;

import com.commind.commind.backend.model.Client;
import com.commind.commind.backend.model.Produit;
import com.commind.commind.backend.repository.ClientRepository;
import com.commind.commind.backend.repository.ProduitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Ajoute des produits et des clients d'exemple au premier démarrage, seulement si les tables sont vides.
 */
@Configuration
public class DonneesInitiales {

    @Bean
    CommandLineRunner chargerProduitsExemple(ProduitRepository produitRepository) {
        return args -> {
            if (produitRepository.count() == 0) {
                produitRepository.save(new Produit("Ciment", "Construction", new BigDecimal("5500")));
                produitRepository.save(new Produit("Peinture", "Construction", new BigDecimal("12000")));
                produitRepository.save(new Produit("Marteau", "Outillage", new BigDecimal("2500")));
            }
        };
    }

    @Bean
    CommandLineRunner chargerClientsExemple(ClientRepository clientRepository) {
        return args -> {
            if (clientRepository.count() == 0) {
                clientRepository.save(new Client("Amadou Traoré", "+223 76 00 00 01", "Bamako, Hamdallaye"));
                clientRepository.save(new Client("Fatoumata Diallo", "+223 66 00 00 02", "Bamako, Kalaban Coura"));
            }
        };
    }
}
