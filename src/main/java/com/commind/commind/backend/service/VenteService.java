package com.commind.commind.backend.service;

import com.commind.commind.backend.config.InfosCommerce;
import com.commind.commind.backend.dto.DetteClientReponse;
import com.commind.commind.backend.dto.PaiementRequete;
import com.commind.commind.backend.dto.RecuReponse;
import com.commind.commind.backend.dto.VenteReponse;
import com.commind.commind.backend.dto.VenteRequete;
import com.commind.commind.backend.exception.RegleMetierException;
import com.commind.commind.backend.model.Client;
import com.commind.commind.backend.model.LigneVente;
import com.commind.commind.backend.model.Paiement;
import com.commind.commind.backend.model.Produit;
import com.commind.commind.backend.model.StatutPaiement;
import com.commind.commind.backend.model.Vente;
import com.commind.commind.backend.repository.ClientRepository;
import com.commind.commind.backend.repository.ProduitRepository;
import com.commind.commind.backend.repository.VenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class VenteService {

    private final VenteRepository venteRepository;
    private final ProduitRepository produitRepository;
    private final ClientRepository clientRepository;
    private final InfosCommerce infosCommerce;

    public VenteService(VenteRepository venteRepository,
                        ProduitRepository produitRepository,
                        ClientRepository clientRepository,
                        InfosCommerce infosCommerce) {
        this.venteRepository = venteRepository;
        this.produitRepository = produitRepository;
        this.clientRepository = clientRepository;
        this.infosCommerce = infosCommerce;
    }

    /**
     * Crée une vente, avec un paiement facultatif. Tout se fait dans une seule transaction :
     * si une règle n'est pas respectée, rien n'est enregistré et aucun stock n'est modifié.
     */
    @Transactional
    public VenteReponse creerVente(VenteRequete requete) {

        Vente vente = new Vente();
        vente.setDateVente(LocalDateTime.now());

        if (requete.clientId() != null) {
            Client client = clientRepository.findById(requete.clientId())
                    .orElseThrow(() -> new RegleMetierException(
                            "Client introuvable (id " + requete.clientId() + ")"));
            vente.setClient(client);
        }

        BigDecimal total = BigDecimal.ZERO;

        for (VenteRequete.LigneRequete ligneRequete : requete.lignes()) {

            Produit produit = produitRepository.findById(ligneRequete.produitId())
                    .orElseThrow(() -> new RegleMetierException(
                            "Produit introuvable (id " + ligneRequete.produitId() + ")"));

            if (!Boolean.TRUE.equals(produit.getActif())) {
                throw new RegleMetierException("Le produit " + produit.getNom() + " est archivé : il ne peut plus être vendu");
            }

            int quantite = ligneRequete.quantite();

            if (produit.getQuantiteStock() < quantite) {
                throw new RegleMetierException("Stock insuffisant pour " + produit.getNom()
                        + " : " + produit.getQuantiteStock() + " en stock, " + quantite + " demandé(s)");
            }

            // La vente fait baisser le stock
            produit.setQuantiteStock(produit.getQuantiteStock() - quantite);

            // Le prix est celui du produit au moment de la vente
            LigneVente ligne = new LigneVente(produit, quantite, produit.getPrix());
            vente.ajouterLigne(ligne);

            total = total.add(ligne.getSousTotal());
        }

        vente.setTotal(total);

        // Paiement fait au moment de la vente (facultatif)
        if (requete.paiement() != null) {
            enregistrerPaiement(vente, requete.paiement());
        }

        // Une vente à crédit (pas payée en entier) doit avoir un client, sinon on ne sait pas qui doit l'argent
        if (vente.getClient() == null && vente.getResteAPayer().signum() > 0) {
            throw new RegleMetierException(
                    "Une vente qui n'est pas payée en entier doit être associée à un client");
        }

        return versReponse(venteRepository.save(vente));
    }

    /**
     * Ajoute un paiement à une vente existante (par exemple le reste d'une avance).
     */
    @Transactional
    public Optional<VenteReponse> ajouterPaiement(Long venteId, PaiementRequete requete) {
        return venteRepository.findById(venteId).map(vente -> {
            enregistrerPaiement(vente, requete);
            return versReponse(venteRepository.save(vente));
        });
    }

    // Règle : un paiement ne peut pas dépasser le reste à payer
    private void enregistrerPaiement(Vente vente, PaiementRequete requete) {
        BigDecimal reste = vente.getResteAPayer();

        if (reste.signum() <= 0) {
            throw new RegleMetierException("Cette vente est déjà entièrement payée");
        }
        if (requete.montant().compareTo(reste) > 0) {
            throw new RegleMetierException("Le paiement (" + requete.montant().toPlainString()
                    + " FCFA) dépasse le reste à payer (" + reste.toPlainString() + " FCFA)");
        }

        vente.ajouterPaiement(new Paiement(requete.montant(), requete.mode(), LocalDateTime.now()));
    }

    /**
     * Historique des ventes, avec des filtres tous facultatifs :
     * période (du / au, dates incluses), statut de paiement, client.
     */
    @Transactional(readOnly = true)
    public List<VenteReponse> listerVentes(LocalDate du, LocalDate au, StatutPaiement statut, Long clientId) {

        if (du != null && au != null && du.isAfter(au)) {
            throw new RegleMetierException("La date de début doit être avant la date de fin");
        }

        List<Vente> ventes;
        if (du == null && au == null) {
            ventes = venteRepository.findAllByOrderByDateVenteDesc();
        } else {
            LocalDateTime debut = (du != null ? du : LocalDate.of(2000, 1, 1)).atStartOfDay();
            LocalDateTime fin = (au != null ? au : LocalDate.now()).atTime(LocalTime.MAX);
            ventes = venteRepository.findByDateVenteBetweenOrderByDateVenteDesc(debut, fin);
        }

        return ventes.stream()
                .filter(v -> statut == null || v.getStatut() == statut)
                .filter(v -> clientId == null || (v.getClient() != null && clientId.equals(v.getClient().getId())))
                .map(this::versReponse)
                .toList();
    }

    /**
     * Reçu d'une vente : informations du commerce + détail de la vente.
     */
    @Transactional(readOnly = true)
    public Optional<RecuReponse> recu(Long venteId) {
        return venteRepository.findById(venteId).map(vente -> {
            VenteReponse v = versReponse(vente);
            return new RecuReponse(
                    infosCommerce.getNom(),
                    infosCommerce.getVille(),
                    infosCommerce.getTelephone(),
                    String.format("V-%06d", v.id()),
                    v.dateVente(),
                    v.nomClient(),
                    v.lignes(),
                    v.total(),
                    v.montantPaye(),
                    v.resteAPayer(),
                    v.statut(),
                    v.paiements());
        });
    }

    @Transactional(readOnly = true)
    public Optional<VenteReponse> trouverVente(Long id) {
        return venteRepository.findById(id).map(this::versReponse);
    }

    /**
     * Carnet de dettes : les clients qui doivent encore de l'argent, du plus gros montant au plus petit.
     */
    @Transactional(readOnly = true)
    public List<DetteClientReponse> carnetDeDettes() {

        Map<Long, List<Vente>> ventesParClient = new LinkedHashMap<>();
        for (Vente vente : venteRepository.findByClientIsNotNull()) {
            ventesParClient.computeIfAbsent(vente.getClient().getId(), id -> new ArrayList<>()).add(vente);
        }

        List<DetteClientReponse> dettes = new ArrayList<>();

        for (List<Vente> ventes : ventesParClient.values()) {
            Client client = ventes.get(0).getClient();
            BigDecimal totalAchats = BigDecimal.ZERO;
            BigDecimal totalPaye = BigDecimal.ZERO;
            int nonSoldees = 0;

            for (Vente vente : ventes) {
                totalAchats = totalAchats.add(vente.getTotal());
                totalPaye = totalPaye.add(vente.getMontantPaye());
                if (vente.getResteAPayer().signum() > 0) {
                    nonSoldees++;
                }
            }

            BigDecimal resteDu = totalAchats.subtract(totalPaye);
            if (resteDu.signum() > 0) {
                dettes.add(new DetteClientReponse(client.getId(), client.getNom(), client.getTelephone(),
                        nonSoldees, totalAchats, totalPaye, resteDu));
            }
        }

        dettes.sort(Comparator.comparing(DetteClientReponse::resteDu).reversed());
        return dettes;
    }

    // Convertit l'entité en réponse JSON simple
    private VenteReponse versReponse(Vente vente) {
        List<VenteReponse.LigneReponse> lignes = vente.getLignes().stream()
                .map(ligne -> new VenteReponse.LigneReponse(
                        ligne.getProduit().getId(),
                        ligne.getProduit().getNom(),
                        ligne.getProduit().getUnite(),
                        ligne.getQuantite(),
                        ligne.getPrixUnitaire(),
                        ligne.getSousTotal()))
                .toList();

        List<VenteReponse.PaiementReponse> paiements = vente.getPaiements().stream()
                .map(p -> new VenteReponse.PaiementReponse(p.getId(), p.getDatePaiement(), p.getMontant(), p.getMode()))
                .toList();

        Client client = vente.getClient();

        return new VenteReponse(
                vente.getId(),
                vente.getDateVente(),
                client != null ? client.getId() : null,
                client != null ? client.getNom() : "Client de passage",
                lignes,
                vente.getTotal(),
                vente.getMontantPaye(),
                vente.getResteAPayer(),
                vente.getStatut(),
                paiements);
    }
}
