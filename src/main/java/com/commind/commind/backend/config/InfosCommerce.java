package com.commind.commind.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Nom, ville et téléphone du commerce, lus dans application.properties.
 * Provisoire : ils viendront de la table commerce avec l'authentification.
 */
@Component
public class InfosCommerce {

    private final String nom;
    private final String ville;
    private final String telephone;

    public InfosCommerce(@Value("${commind.commerce.nom}") String nom,
                         @Value("${commind.commerce.ville}") String ville,
                         @Value("${commind.commerce.telephone}") String telephone) {
        this.nom = nom;
        this.ville = ville;
        this.telephone = telephone;
    }

    public String getNom() {
        return nom;
    }

    public String getVille() {
        return ville;
    }

    public String getTelephone() {
        return telephone;
    }
}
