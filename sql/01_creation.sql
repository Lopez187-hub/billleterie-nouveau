-- Création de la base TransGabon Express (MySQL 8)
-- NB : Hibernate (ddl-auto=update) crée aussi ces tables automatiquement au démarrage.
CREATE DATABASE IF NOT EXISTS transgabon CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE transgabon;

CREATE TABLE IF NOT EXISTS utilisateur (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  mot_de_passe VARCHAR(255) NOT NULL,
  telephone VARCHAR(255),
  role ENUM('CLIENT','AGENT','ADMIN') NOT NULL
);

CREATE TABLE IF NOT EXISTS ville (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS ligne (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  ville_depart_id BIGINT NOT NULL,
  ville_arrivee_id BIGINT NOT NULL,
  prix DECIMAL(12,2) NOT NULL,
  duree_estimee INT NOT NULL,
  FOREIGN KEY (ville_depart_id) REFERENCES ville(id),
  FOREIGN KEY (ville_arrivee_id) REFERENCES ville(id)
);

CREATE TABLE IF NOT EXISTS bus (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  immatriculation VARCHAR(255) NOT NULL UNIQUE,
  capacite INT NOT NULL,
  statut ENUM('ACTIF','MAINTENANCE') NOT NULL
);

CREATE TABLE IF NOT EXISTS voyage (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  ligne_id BIGINT NOT NULL,
  bus_id BIGINT NOT NULL,
  date_depart DATE NOT NULL,
  heure_depart TIME NOT NULL,
  places_disponibles INT NOT NULL,
  statut ENUM('PROGRAMME','ANNULE','TERMINE') NOT NULL,
  FOREIGN KEY (ligne_id) REFERENCES ligne(id),
  FOREIGN KEY (bus_id) REFERENCES bus(id)
);

CREATE TABLE IF NOT EXISTS reservation (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL,
  voyage_id BIGINT NOT NULL,
  date_reservation DATETIME(6),
  statut ENUM('CONFIRMEE','ANNULEE') NOT NULL,
  prix_unitaire DECIMAL(12,2),
  montant_total DECIMAL(12,2),
  montant_rembourse DECIMAL(12,2),
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
  FOREIGN KEY (voyage_id) REFERENCES voyage(id)
);

CREATE TABLE IF NOT EXISTS billet (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  reservation_id BIGINT NOT NULL,
  reference VARCHAR(255) NOT NULL UNIQUE,
  numero_siege INT NOT NULL,
  nom_passager VARCHAR(255) NOT NULL,
  statut ENUM('VALIDE','ANNULE','EMBARQUE') NOT NULL,
  FOREIGN KEY (reservation_id) REFERENCES reservation(id)
);
