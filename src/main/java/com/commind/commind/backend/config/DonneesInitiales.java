package com.commind.commind.backend.config;

import com.commind.commind.backend.model.Produit;
import com.commind.commind.backend.repository.ProduitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Ajoute 3 produits d'exemple au premier démarrage, seulement si la table est vide.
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
}
