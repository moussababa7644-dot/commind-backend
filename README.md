# ComMind — Backend

Application web de gestion commerciale pour les petits commerces au Mali (quincailleries, boutiques…).
Objectif : remplacer le cahier et Excel par une seule application simple, utilisable sur téléphone, tablette ou ordinateur.

## Fonctionnalités prévues (MVP)

- Gestion des produits (nom, catégorie, prix en FCFA)
- Gestion des clients
- Ventes avec plusieurs produits et calcul automatique du total
- Paiements complets ou partiels, suivi des dettes clients
- Historique des ventes et reçus
- Tableau de bord (chiffre d'affaires, produits les plus vendus, sommes dues)

## Technologies

- Java 21
- Spring Boot (API REST)
- Maven
- PostgreSQL + Spring Data JPA
- Frontend HTML / CSS / JavaScript (à venir)

## État actuel

API Produits (données enregistrées dans PostgreSQL) :

| Méthode | URL               | Action                  |
|---------|-------------------|-------------------------|
| GET     | `/produits`       | Lister les produits     |
| GET     | `/produits/{id}`  | Afficher un produit     |
| POST    | `/produits`       | Ajouter un produit      |
| PUT     | `/produits/{id}`  | Modifier un produit     |
| DELETE  | `/produits/{id}`  | Supprimer un produit jamais vendu |
| PUT     | `/produits/{id}/archiver`  | Archiver un produit (n'est plus vendu, reste dans l'historique) |
| PUT     | `/produits/{id}/reactiver` | Réactiver un produit archivé |

API Clients :

| Méthode | URL                | Action                         |
|---------|--------------------|--------------------------------|
| GET     | `/clients`         | Lister les clients             |
| GET     | `/clients?nom=...` | Rechercher un client par nom   |
| GET     | `/clients/{id}`    | Afficher un client             |
| POST    | `/clients`         | Ajouter un client              |
| PUT     | `/clients/{id}`    | Modifier un client             |
| DELETE  | `/clients/{id}`    | Supprimer un client            |

API Ventes :

| Méthode | URL             | Action                                                   |
|---------|-----------------|----------------------------------------------------------|
| GET     | `/ventes`       | Historique (les plus récentes d'abord), filtres facultatifs `du`, `au`, `statut`, `clientId` |
| GET     | `/ventes/{id}/recu` | Reçu de la vente (commerce, articles, total, payé, reste) |
| GET     | `/tableau-de-bord` | Ventes et encaissé du jour, reste à recevoir, stock faible, top produits |
| GET     | `/ventes/{id}`  | Afficher une vente et ses lignes                         |
| POST    | `/ventes`       | Créer une vente (total calculé, stock diminué, paiement facultatif) |
| POST    | `/ventes/{id}/paiements` | Ajouter un paiement (complet ou partiel) |
| GET     | `/clients/dettes` | Carnet de dettes : clients qui doivent de l'argent |

Exemple de vente : `{"clientId": 1, "lignes": [{"produitId": 1, "quantite": 10}], "paiement": {"montant": 20000, "mode": "ORANGE_MONEY"}}`

Modes de paiement : `ESPECES`, `ORANGE_MONEY`, `MOOV_MONEY`, `VIREMENT`, `AUTRE`. Statut d'une vente : `NON_PAYEE`, `PARTIELLE`, `PAYEE`.

Validation : un nom ou une catégorie vide, ou un prix négatif, renvoie une erreur 400 avec un message par champ.

Prochaines étapes : frontend (HTML, CSS, JavaScript), puis connexion et sécurité.

## Lancer le projet

Prérequis : PostgreSQL avec une base `commind`, et la variable d'environnement `DB_PASSWORD` (mot de passe de l'utilisateur `postgres`).

```bash
./mvnw spring-boot:run
```

L'API est ensuite disponible sur `http://localhost:8080`.

## Auteur

Moussa Camara — étudiant en cycle ingénieur informatique.
