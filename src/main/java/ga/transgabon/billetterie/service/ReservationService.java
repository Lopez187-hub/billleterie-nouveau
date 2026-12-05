package ga.transgabon.billetterie.service;

import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.*;
import ga.transgabon.billetterie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class ReservationService {

    public static final int MAX_PLACES = 5;
    public static final int DELAI_ANNULATION_HEURES = 3;

    private final VoyageRepository voyageRepository;
    private final ReservationRepository reservationRepository;
    private final BilletRepository billetRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final Clock clock;

    /**
     * Réserve des sièges sur un voyage.
     * @param passagers numéro de siège -> nom du passager
     */
    @Transactional
    public Reservation reserver(String email, Long voyageId, Map<Integer, String> passagers) {
        int nb = passagers.size();
        if (nb < 1 || nb > MAX_PLACES) {
            throw new BusinessException("Vous pouvez réserver entre 1 et " + MAX_PLACES + " places.");
        }
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable."));
        // verrou pessimiste : évite deux attributions du même siège en concurrence
        Voyage voyage = voyageRepository.findByIdForUpdate(voyageId)
                .orElseThrow(() -> new BusinessException("Voyage introuvable."));

        if (voyage.getStatut() != Voyage.Statut.PROGRAMME) {
            throw new BusinessException("Ce voyage est annulé ou terminé.");
        }
        if (!voyage.getDebut().isAfter(LocalDateTime.now(clock))) {
            throw new BusinessException("Ce voyage est déjà parti.");
        }
        if (voyage.getPlacesDisponibles() <= 0) {
            throw new BusinessException("Ce voyage est complet.");
        }
        if (voyage.getPlacesDisponibles() < nb) {
            throw new BusinessException("Il ne reste que " + voyage.getPlacesDisponibles() + " place(s) sur ce voyage.");
        }

        int capacite = voyage.getBus().getCapacite();
        List<Integer> occupes = billetRepository.siegesOccupes(voyageId, Billet.Statut.ANNULE);
        for (Map.Entry<Integer, String> e : passagers.entrySet()) {
            int siege = e.getKey();
            if (siege < 1 || siege > capacite) {
                throw new BusinessException("Le siège " + siege + " n'existe pas dans ce bus.");
            }
            if (occupes.contains(siege)) {
                throw new BusinessException("Le siège " + siege + " est déjà pris.");
            }
            if (e.getValue() == null || e.getValue().isBlank()) {
                throw new BusinessException("Le nom du passager du siège " + siege + " est obligatoire.");
            }
        }

        BigDecimal prix = voyage.getLigne().getPrix();
        Reservation r = new Reservation();
        r.setUtilisateur(user);
        r.setVoyage(voyage);
        r.setDateReservation(LocalDateTime.now(clock));
        r.setStatut(Reservation.Statut.CONFIRMEE);
        r.setPrixUnitaire(prix);
        r.setMontantTotal(calculerMontant(prix, nb));

        Set<String> utilisees = new HashSet<>();
        for (Map.Entry<Integer, String> e : passagers.entrySet()) {
            Billet b = new Billet();
            b.setReservation(r);
            b.setNumeroSiege(e.getKey());
            b.setNomPassager(e.getValue().trim());
            b.setStatut(Billet.Statut.VALIDE);
            b.setReference(genererReference(voyage.getDateDepart(), utilisees));
            r.getBillets().add(b);
        }

        voyage.setPlacesDisponibles(voyage.getPlacesDisponibles() - nb);
        voyageRepository.save(voyage);
        return reservationRepository.save(r);
    }

    public static BigDecimal calculerMontant(BigDecimal prixUnitaire, int nbPlaces) {
        return prixUnitaire.multiply(BigDecimal.valueOf(nbPlaces));
    }

    /** Annulation possible jusqu'à 3 h avant le départ (remboursement intégral), refusée ensuite. */
    @Transactional
    public Reservation annuler(Long reservationId, String email) {
        Reservation r = trouverPourUtilisateur(reservationId, email);
        if (r.getStatut() == Reservation.Statut.ANNULEE) {
            throw new BusinessException("Cette réservation est déjà annulée.");
        }
        Voyage voyage = voyageRepository.findByIdForUpdate(r.getVoyage().getId())
                .orElseThrow(() -> new BusinessException("Voyage introuvable."));
        LocalDateTime limite = voyage.getDebut().minusHours(DELAI_ANNULATION_HEURES);
        if (LocalDateTime.now(clock).isAfter(limite)) {
            throw new BusinessException("Annulation impossible : moins de " + DELAI_ANNULATION_HEURES
                    + " h avant le départ.");
        }
        long actifs = r.getBillets().stream().filter(b -> b.getStatut() == Billet.Statut.VALIDE).count();
        r.getBillets().forEach(b -> b.setStatut(Billet.Statut.ANNULE));
        r.setStatut(Reservation.Statut.ANNULEE);
        r.setMontantRembourse(r.getMontantTotal());
        voyage.setPlacesDisponibles(voyage.getPlacesDisponibles() + (int) actifs);
        voyageRepository.save(voyage);
        return reservationRepository.save(r);
    }

    public List<Reservation> mesReservations(String email) {
        return reservationRepository.findByUtilisateurEmailOrderByDateReservationDesc(email);
    }

    /** Un client ne voit et n'annule que ses propres réservations. */
    public Reservation trouverPourUtilisateur(Long id, String email) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Réservation introuvable."));
        if (!r.getUtilisateur().getEmail().equals(email)) {
            throw new BusinessException("Accès refusé à cette réservation.");
        }
        return r;
    }

    public List<Integer> siegesOccupes(Long voyageId) {
        return billetRepository.siegesOccupes(voyageId, Billet.Statut.ANNULE);
    }

    /** Validation de l'embarquement par un agent. */
    @Transactional
    public Billet embarquer(String reference) {
        Billet b = billetRepository.findByReference(reference.trim().toUpperCase())
                .orElseThrow(() -> new BusinessException("Billet introuvable : " + reference));
        if (b.getStatut() == Billet.Statut.ANNULE) {
            throw new BusinessException("Ce billet est annulé.");
        }
        if (b.getStatut() == Billet.Statut.EMBARQUE) {
            throw new BusinessException("Ce passager a déjà embarqué.");
        }
        if (b.getReservation().getVoyage().getStatut() != Voyage.Statut.PROGRAMME) {
            throw new BusinessException("Le voyage est annulé ou terminé.");
        }
        b.setStatut(Billet.Statut.EMBARQUE);
        return billetRepository.save(b);
    }

    private String genererReference(LocalDate date, Set<String> utilisees) {
        String ref;
        do {
            ref = String.format("TGE-%s-%04d", date.format(DateTimeFormatter.BASIC_ISO_DATE),
                    ThreadLocalRandom.current().nextInt(1, 10000));
        } while (utilisees.contains(ref) || billetRepository.existsByReference(ref));
        utilisees.add(ref);
        return ref;
    }
}
