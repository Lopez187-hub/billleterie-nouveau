package ga.transgabon.billetterie.service;

import ga.transgabon.billetterie.dto.VoyageForm;
import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.*;
import ga.transgabon.billetterie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VoyageService {
    private final VoyageRepository voyageRepository;
    private final LigneRepository ligneRepository;
    private final BusRepository busRepository;
    private final ReservationRepository reservationRepository;
    private final Clock clock;

    public List<Voyage> tous() { return voyageRepository.findAllByOrderByDateDepartDescHeureDepartDesc(); }

    public Voyage trouver(Long id) {
        return voyageRepository.findById(id).orElseThrow(() -> new BusinessException("Voyage introuvable."));
    }

    /** Voyages programmés, non encore partis, pour un trajet et une date. */
    public List<Voyage> rechercher(Long depart, Long arrivee, LocalDate date) {
        LocalDateTime now = LocalDateTime.now(clock);
        return voyageRepository.rechercher(depart, arrivee, date, Voyage.Statut.PROGRAMME).stream()
                .filter(v -> v.getDebut().isAfter(now))
                .toList();
    }

    @Transactional
    public Voyage creer(VoyageForm f) {
        Ligne ligne = ligneRepository.findById(f.getLigneId())
                .orElseThrow(() -> new BusinessException("Ligne introuvable."));
        Bus bus = busRepository.findById(f.getBusId())
                .orElseThrow(() -> new BusinessException("Bus introuvable."));
        return creer(ligne, bus, f.getDateDepart(), f.getHeureDepart());
    }

    @Transactional
    public Voyage creer(Ligne ligne, Bus bus, LocalDate date, java.time.LocalTime heure) {
        if (bus.getStatut() != Bus.Statut.ACTIF) {
            throw new BusinessException("Ce bus est en maintenance.");
        }
        Voyage v = new Voyage();
        v.setLigne(ligne);
        v.setBus(bus);
        v.setDateDepart(date);
        v.setHeureDepart(heure);
        if (!v.getDebut().isAfter(LocalDateTime.now(clock))) {
            throw new BusinessException("La date de départ doit être dans le futur.");
        }
        verifierChevauchement(v);
        v.setPlacesDisponibles(bus.getCapacite());
        v.setStatut(Voyage.Statut.PROGRAMME);
        return voyageRepository.save(v);
    }

    /** Règle : un bus ne peut pas être affecté à deux voyages qui se chevauchent. */
    void verifierChevauchement(Voyage nouveau) {
        LocalDate d = nouveau.getDateDepart();
        List<Voyage> existants = voyageRepository.findByBusIdAndStatutNotAndDateDepartBetween(
                nouveau.getBus().getId(), Voyage.Statut.ANNULE, d.minusDays(2), d.plusDays(2));
        for (Voyage o : existants) {
            if (nouveau.getDebut().isBefore(o.getFin()) && o.getDebut().isBefore(nouveau.getFin())) {
                throw new BusinessException("Ce bus est déjà affecté au voyage " + o.getLigne().getLibelle()
                        + " du " + o.getDebut().toLocalDate() + " à " + o.getHeureDepart() + " (chevauchement).");
            }
        }
    }

    /** Annule le voyage et rembourse intégralement toutes les réservations confirmées. */
    @Transactional
    public void annuler(Long id) {
        Voyage v = voyageRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessException("Voyage introuvable."));
        if (v.getStatut() == Voyage.Statut.ANNULE) return;
        v.setStatut(Voyage.Statut.ANNULE);
        for (Reservation r : reservationRepository.findByVoyageIdAndStatut(id, Reservation.Statut.CONFIRMEE)) {
            r.setStatut(Reservation.Statut.ANNULEE);
            r.setMontantRembourse(r.getMontantTotal());
            r.getBillets().forEach(b -> b.setStatut(Billet.Statut.ANNULE));
        }
        voyageRepository.save(v);
    }
}
