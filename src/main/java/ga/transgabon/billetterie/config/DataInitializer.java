package ga.transgabon.billetterie.config;

import ga.transgabon.billetterie.model.*;
import ga.transgabon.billetterie.repository.*;
import ga.transgabon.billetterie.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * Jeu de données de démonstration.
 * - Au premier lancement : comptes, villes, lignes (toutes les villes sont reliées entre elles dans les 2 sens), bus.
 * - À chaque lancement : complète les voyages des 30 prochains jours.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final int JOURS = 30;

    private record Trajet(String a, String b, int dureeMinutes, int prix) {}

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurService utilisateurService;
    private final VilleRepository villeRepository;
    private final LigneRepository ligneRepository;
    private final BusRepository busRepository;
    private final VoyageRepository voyageRepository;
    private final Clock clock;

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() == 0) {
            creerComptes();
            creerReseau();
        }
        completerVoyages();
    }

    private void creerComptes() {
        utilisateurService.creer("Administrateur", "admin@transgabon.ga", "admin123", "+24101000001", Utilisateur.Role.ADMIN);
        utilisateurService.creer("Agent Guichet", "agent@transgabon.ga", "agent123", "+24101000002", Utilisateur.Role.AGENT);
        utilisateurService.creer("Marie Obame", "client@transgabon.ga", "client123", "+24106123456", Utilisateur.Role.CLIENT);
    }

    /** Chaque paire de villes est reliée dans les deux sens (aller ET retour). */
    private void creerReseau() {
        Map<String, Ville> villes = new LinkedHashMap<>();
        for (String nom : List.of("Libreville", "Port-Gentil", "Franceville", "Oyem", "Lambaréné")) {
            villes.put(nom, villeRepository.save(new Ville(nom)));
        }
        List<Trajet> trajets = List.of(
                new Trajet("Libreville", "Lambaréné", 240, 8000),
                new Trajet("Libreville", "Oyem", 420, 15000),
                new Trajet("Libreville", "Port-Gentil", 360, 20000),
                new Trajet("Libreville", "Franceville", 600, 25000),
                new Trajet("Lambaréné", "Port-Gentil", 240, 12000),
                new Trajet("Lambaréné", "Oyem", 300, 12000),
                new Trajet("Lambaréné", "Franceville", 480, 18000),
                new Trajet("Oyem", "Franceville", 840, 30000),
                new Trajet("Oyem", "Port-Gentil", 780, 30000),
                new Trajet("Port-Gentil", "Franceville", 960, 38000));

        int numeroBus = 1;
        for (Trajet t : trajets) {
            ligne(villes.get(t.a()), villes.get(t.b()), t.prix(), t.dureeMinutes());
            bus(numeroBus++);
            ligne(villes.get(t.b()), villes.get(t.a()), t.prix(), t.dureeMinutes());
            bus(numeroBus++);
        }
    }

    /** Un bus dédié par ligne : aucun chevauchement possible. Trajets courts : 2 départs/jour, longs : 1. */
    private void completerVoyages() {
        List<Ligne> lignes = ligneRepository.findAll(Sort.by("id"));
        List<Bus> buses = busRepository.findAll(Sort.by("id"));
        LocalDate aujourdhui = LocalDate.now(clock);
        List<Voyage> aCreer = new ArrayList<>();

        for (int i = 0; i < Math.min(lignes.size(), buses.size()); i++) {
            Ligne ligne = lignes.get(i);
            Bus bus = buses.get(i);
            if (bus.getStatut() != Bus.Statut.ACTIF) continue;

            List<LocalTime> heures = ligne.getDureeEstimee() <= 480
                    ? List.of(LocalTime.of(6, 0).plusMinutes(30L * (i % 3)), LocalTime.of(16, 0))
                    : List.of(LocalTime.of(5, 0).plusMinutes(30L * (i % 3)));

            for (int d = 0; d < JOURS; d++) {
                LocalDate date = aujourdhui.plusDays(d);
                if (voyageRepository.existsByLigneIdAndDateDepart(ligne.getId(), date)) continue;
                for (LocalTime h : heures) {
                    Voyage v = new Voyage();
                    v.setLigne(ligne);
                    v.setBus(bus);
                    v.setDateDepart(date);
                    v.setHeureDepart(h);
                    v.setPlacesDisponibles(bus.getCapacite());
                    v.setStatut(Voyage.Statut.PROGRAMME);
                    aCreer.add(v);
                }
            }
        }
        voyageRepository.saveAll(aCreer);
    }

    private void ligne(Ville dep, Ville arr, int prix, int duree) {
        Ligne l = new Ligne();
        l.setVilleDepart(dep);
        l.setVilleArrivee(arr);
        l.setPrix(BigDecimal.valueOf(prix));
        l.setDureeEstimee(duree);
        ligneRepository.save(l);
    }

    private void bus(int numero) {
        Bus b = new Bus();
        b.setImmatriculation(String.format("GA-%03d-TG", numero));
        b.setCapacite(numero % 2 == 0 ? 45 : 50);
        b.setStatut(Bus.Statut.ACTIF);
        busRepository.save(b);
    }
}
