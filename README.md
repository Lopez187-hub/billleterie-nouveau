# TransGabon Express – Billetterie de bus interurbain

Application web Spring Boot 3 (Java 17, Maven, H2 / MySQL 8, Spring Data JPA, Spring Security, Thymeleaf + Bootstrap).

## Lancer (aucune base de données à installer)
La base **H2** est intégrée : elle se crée toute seule dans le dossier `data/` au premier lancement.

**Prérequis :** Java 17+ et Maven (ou un IDE : VS Code, Eclipse, IntelliJ qui gère Maven).

1. Dans le dossier du projet (celui qui contient `pom.xml`) : `mvn spring-boot:run`
   (Windows : double-clic sur `lancer.bat` (télécharge Maven automatiquement s’il est absent)).
   Avec un IDE : lancer la classe `BilletterieApplication`.
2. Ouvrir http://localhost:8080
3. Tests : `mvn test` (13 tests unitaires, JUnit 5 + Mockito).

Réseau de démonstration : 5 villes (Libreville, Port-Gentil, Franceville, Oyem, Lambaréné), **toutes reliées entre elles dans les deux sens** (20 lignes) ; les voyages des 30 prochains jours sont générés automatiquement à chaque démarrage.
Pour repartir de zéro : arrêter l'application et supprimer le dossier `data/`.

### Option : utiliser MySQL
`mvn spring-boot:run -Dspring-boot.run.profiles=mysql` (réglages dans `application-mysql.properties`, mot de passe `root` vide pour XAMPP). Scripts SQL dans `sql/`.

## Comptes de démonstration
| Rôle | Email | Mot de passe |
|---|---|---|
| ADMIN | admin@transgabon.ga | admin123 |
| AGENT | agent@transgabon.ga | agent123 |
| CLIENT | client@transgabon.ga | client123 |

## Architecture
`controller` → `service` → `repository` → `model` (entités JPA). `dto` pour les formulaires, `config` pour la sécurité et les données de démo.

## Fonctionnalités
- Inscription / connexion / profil (BCrypt, rôles CLIENT, AGENT, ADMIN)
- CRUD villes, lignes (prix, durée), bus, voyages (admin)
- Recherche de voyages (départ, arrivée, date), réservation de 1 à 5 sièges avec choix des numéros
- Billets avec référence unique `TGE-AAAAMMJJ-NNNN`, historique, annulation
- Agent : vente au guichet (même parcours que le client) et validation d'embarquement par référence
- Tableau de bord admin : voyages du jour, taux de remplissage, recettes

## Règles de gestion
- Siège unique par voyage (verrou pessimiste + contrôle des sièges occupés)
- Pas de réservation si voyage complet, passé ou annulé
- Annulation autorisée jusqu'à 3 h avant le départ (remboursement intégral) ; refusée au-delà
- `placesDisponibles` mis à jour dans des transactions `@Transactional`
- Un bus ne peut pas avoir deux voyages qui se chevauchent
- Le prix de la ligne est copié dans la réservation (`prixUnitaire`)
- Un client ne voit et n'annule que ses propres réservations ; seul l'admin gère lignes et tarifs
- Validation : email, téléphone `+241` + 7/8 chiffres, 1 à 5 places

## Travail en équipe (Git)
Un dépôt, une branche par fonctionnalité, commits réguliers de chaque membre.

## Mise en ligne (Render, offre gratuite)
Le projet contient un `Dockerfile`. Sur Render : *New → Web Service* → choisir le dépôt GitHub → *Language : Docker* → offre *Free*.
Le port est lu depuis la variable `PORT`. Les données H2 sont recréées à chaque redémarrage (système de fichiers éphémère).
