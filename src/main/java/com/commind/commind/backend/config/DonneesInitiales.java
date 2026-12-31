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
                produitRepository.save(produitAvecStock("Ciment", "Construction", "sac", "5500", 100));
                produitRepository.save(produitAvecStock("Peinture", "Construction", "pot", "12000", 30));
                produitRepository.save(produitAvecStock("Marteau", "Outillage", "pièce", "2500", 20));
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

    private static Produit produitAvecStock(String nom, String categorie, String unite, String prix, int stock) {
        Produit produit = new Produit(nom, categorie, new BigDecimal(prix));
        produit.setUnite(unite);
        produit.setQuantiteStock(stock);
        return produit;
    }
}
