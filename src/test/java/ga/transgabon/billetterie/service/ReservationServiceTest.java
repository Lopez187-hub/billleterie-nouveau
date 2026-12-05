package ga.transgabon.billetterie.service;

import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.*;
import ga.transgabon.billetterie.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReservationServiceTest {

    @Mock VoyageRepository voyageRepository;
    @Mock ReservationRepository reservationRepository;
    @Mock BilletRepository billetRepository;
    @Mock UtilisateurRepository utilisateurRepository;

    // « maintenant » = 24/11/2026 08:00
    final Clock clock = Clock.fixed(Instant.parse("2026-11-24T08:00:00Z"), ZoneId.of("UTC"));
    ReservationService service;
    Utilisateur marie;
    Voyage voyage;

    @BeforeEach
    void setUp() {
        service = new ReservationService(voyageRepository, reservationRepository, billetRepository,
                utilisateurRepository, clock);

        marie = new Utilisateur();
        marie.setId(1L);
        marie.setEmail("marie@mail.ga");
        marie.setNom("Marie");

        voyage = voyage(LocalDate.of(2026, 11, 25), LocalTime.of(7, 0), 50);

        when(utilisateurRepository.findByEmail("marie@mail.ga")).thenReturn(Optional.of(marie));
        when(voyageRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(voyage));
        when(billetRepository.siegesOccupes(eq(10L), any())).thenReturn(List.of(3));
        when(billetRepository.existsByReference(any())).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Voyage voyage(LocalDate date, LocalTime heure, int places) {
        Ville lbv = new Ville("Libreville");
        Ville lam = new Ville("Lambaréné");
        Ligne ligne = new Ligne();
        ligne.setVilleDepart(lbv);
        ligne.setVilleArrivee(lam);
        ligne.setPrix(new BigDecimal("8000"));
        ligne.setDureeEstimee(240);
        Bus bus = new Bus();
        bus.setId(1L);
        bus.setCapacite(50);
        Voyage v = new Voyage();
        v.setId(10L);
        v.setLigne(ligne);
        v.setBus(bus);
        v.setDateDepart(date);
        v.setHeureDepart(heure);
        v.setPlacesDisponibles(places);
        v.setStatut(Voyage.Statut.PROGRAMME);
        return v;
    }

    private Map<Integer, String> passagers(Integer... sieges) {
        Map<Integer, String> m = new LinkedHashMap<>();
        for (Integer s : sieges) m.put(s, "Passager " + s);
        return m;
    }

    @Test
    void reservationReussie() {
        Reservation r = service.reserver("marie@mail.ga", 10L, passagers(1, 2));

        assertEquals(Reservation.Statut.CONFIRMEE, r.getStatut());
        assertEquals(2, r.getBillets().size());
        assertEquals(48, voyage.getPlacesDisponibles());
        assertEquals(new BigDecimal("16000"), r.getMontantTotal());
        assertEquals(new BigDecimal("8000"), r.getPrixUnitaire());
        r.getBillets().forEach(b -> assertTrue(b.getReference().startsWith("TGE-20261125-")));
    }

    @Test
    void voyageCompletRefuse() {
        voyage.setPlacesDisponibles(0);
        BusinessException e = assertThrows(BusinessException.class,
                () -> service.reserver("marie@mail.ga", 10L, passagers(1)));
        assertTrue(e.getMessage().contains("complet"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void siegeDejaPrisRefuse() {
        BusinessException e = assertThrows(BusinessException.class,
                () -> service.reserver("marie@mail.ga", 10L, passagers(3)));
        assertTrue(e.getMessage().contains("déjà pris"));
        assertEquals(50, voyage.getPlacesDisponibles());
    }

    @Test
    void voyagePasseRefuse() {
        voyage.setDateDepart(LocalDate.of(2026, 11, 24));
        voyage.setHeureDepart(LocalTime.of(6, 0));
        assertThrows(BusinessException.class, () -> service.reserver("marie@mail.ga", 10L, passagers(1)));
    }

    @Test
    void voyageAnnuleRefuse() {
        voyage.setStatut(Voyage.Statut.ANNULE);
        assertThrows(BusinessException.class, () -> service.reserver("marie@mail.ga", 10L, passagers(1)));
    }

    @Test
    void plusDeCinqPlacesRefuse() {
        assertThrows(BusinessException.class,
                () -> service.reserver("marie@mail.ga", 10L, passagers(1, 2, 4, 5, 6, 7)));
    }

    @Test
    void annulationDansLesDelaisRembourseEtLiberePlaces() {
        Reservation r = service.reserver("marie@mail.ga", 10L, passagers(1, 2));
        r.setId(99L);
        when(reservationRepository.findById(99L)).thenReturn(Optional.of(r));

        Reservation annulee = service.annuler(99L, "marie@mail.ga");

        assertEquals(Reservation.Statut.ANNULEE, annulee.getStatut());
        assertEquals(annulee.getMontantTotal(), annulee.getMontantRembourse());
        assertEquals(50, voyage.getPlacesDisponibles());
        annulee.getBillets().forEach(b -> assertEquals(Billet.Statut.ANNULE, b.getStatut()));
    }

    @Test
    void annulationHorsDelaiRefusee() {
        Reservation r = service.reserver("marie@mail.ga", 10L, passagers(1));
        r.setId(99L);
        when(reservationRepository.findById(99L)).thenReturn(Optional.of(r));
        // départ demain 07:00 ; on avance l'horloge à 05:00 le même jour (moins de 3 h avant)
        ReservationService tard = new ReservationService(voyageRepository, reservationRepository, billetRepository,
                utilisateurRepository, Clock.fixed(Instant.parse("2026-11-25T05:00:00Z"), ZoneId.of("UTC")));

        BusinessException e = assertThrows(BusinessException.class, () -> tard.annuler(99L, "marie@mail.ga"));
        assertTrue(e.getMessage().contains("Annulation impossible"));
        assertEquals(Reservation.Statut.CONFIRMEE, r.getStatut());
    }

    @Test
    void annulationParUnAutreUtilisateurRefusee() {
        Reservation r = service.reserver("marie@mail.ga", 10L, passagers(1));
        r.setId(99L);
        when(reservationRepository.findById(99L)).thenReturn(Optional.of(r));
        assertThrows(BusinessException.class, () -> service.annuler(99L, "autre@mail.ga"));
    }

    @Test
    void calculMontantTotal() {
        assertEquals(new BigDecimal("40000"),
                ReservationService.calculerMontant(new BigDecimal("8000"), 5));
    }
}
