package com.commind.commind.backend.repository;

import com.commind.commind.backend.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {

    // Spring Data écrit la requête tout seul à partir du nom de la méthode :
    // SELECT * FROM client WHERE LOWER(nom) LIKE LOWER('%texte%')
    List<Client> findByNomContainingIgnoreCase(String nom);
}
