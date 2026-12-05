-- Jeu de données de démonstration (exécuter après 01_creation.sql, sur une base vide)
-- Comptes : admin@transgabon.ga / admin123 ; agent@transgabon.ga / agent123 ; client@transgabon.ga / client123
USE transgabon;

INSERT INTO utilisateur (nom, email, mot_de_passe, telephone, role) VALUES
('Administrateur','admin@transgabon.ga','$2b$10$uYNziJAHCyd5jaSKWpjvJOVIerOocIpZfDFAO95tB17AdsUrjvMhG','+24101000001','ADMIN'),
('Agent Guichet','agent@transgabon.ga','$2b$10$Tc37r4jyng1IWLaZX1v84ua9Dcl9NCsgNGjRtMwWV5B3Yu8JeQ5XW','+24101000002','AGENT'),
('Marie Obame','client@transgabon.ga','$2b$10$NA7WrgbMHmOCGQMse8gULeYyWoYigwBiRjFXbf/fUvi8gZu.s8ghi','+24106123456','CLIENT');

INSERT INTO ville (nom) VALUES ('Libreville'),('Port-Gentil'),('Franceville'),('Oyem'),('Lambaréné');

INSERT INTO ligne (ville_depart_id, ville_arrivee_id, prix, duree_estimee) VALUES
(1,5,8000,240),(5,1,8000,240),(1,4,15000,420),(4,1,15000,420),
(1,3,25000,600),(3,1,25000,600),(1,2,20000,360),(2,1,20000,360);

INSERT INTO bus (immatriculation, capacite, statut) VALUES
('GA-123-LB',50,'ACTIF'),('GA-456-OY',45,'ACTIF'),('GA-789-FV',50,'ACTIF'),('GA-321-PG',40,'ACTIF');

-- Voyages des 3 prochains jours (ligne, bus, jour, heure)
INSERT INTO voyage (ligne_id, bus_id, date_depart, heure_depart, places_disponibles, statut)
SELECT l, b, DATE_ADD(CURDATE(), INTERVAL d DAY), h, c, 'PROGRAMME'
FROM (SELECT 0 d UNION SELECT 1 UNION SELECT 2 UNION SELECT 3) jours
CROSS JOIN (
  SELECT 1 l, 1 b, '07:00:00' h, 50 c UNION ALL SELECT 2,1,'14:00:00',50
  UNION ALL SELECT 3,2,'06:00:00',45 UNION ALL SELECT 4,2,'15:00:00',45
  UNION ALL SELECT 5,3,'05:00:00',50 UNION ALL SELECT 6,3,'17:00:00',50
  UNION ALL SELECT 7,4,'08:00:00',40 UNION ALL SELECT 8,4,'16:00:00',40
) modeles;
