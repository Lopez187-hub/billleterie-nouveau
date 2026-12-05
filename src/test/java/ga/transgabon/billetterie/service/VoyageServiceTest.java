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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VoyageServiceTest {

    @Mock VoyageRepository voyageRepository;
    @Mock LigneRepository ligneRepository;
    @Mock BusRepository busRepository;
    @Mock ReservationRepository reservationRepository;

    final Clock clock = Clock.fixed(Instant.parse("2026-11-24T08:00:00Z"), ZoneId.of("UTC"));
    VoyageService service;
    Ligne ligne;
    Bus bus;
    final LocalDate demain = LocalDate.of(2026, 11, 25);

    @BeforeEach
    void setUp() {
        service = new VoyageService(voyageRepository, ligneRepository, busRepository, reservationRepository, clock);
        ligne = new Ligne();
        ligne.setVilleDepart(new Ville("Libreville"));
        ligne.setVilleArrivee(new Ville("Lambaréné"));
        ligne.setPrix(BigDecimal.valueOf(8000));
        ligne.setDureeEstimee(240); // 4 h
        bus = new Bus();
        bus.setId(1L);
        bus.setCapacite(50);
        bus.setStatut(Bus.Statut.ACTIF);

        Voyage existant = new Voyage();
        existant.setId(1L);
        existant.setLigne(ligne);
        existant.setBus(bus);
        existant.setDateDepart(demain);
        existant.setHeureDepart(LocalTime.of(7, 0)); // 07:00 -> 11:00
        existant.setStatut(Voyage.Statut.PROGRAMME);
        when(voyageRepository.findByBusIdAndStatutNotAndDateDepartBetween(any(), any(), any(), any()))
                .thenReturn(List.of(existant));
        when(voyageRepository.save(any(Voyage.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void busDejaAffecteSurCreneauChevauchantRefuse() {
        assertThrows(BusinessException.class, () -> service.creer(ligne, bus, demain, LocalTime.of(9, 0)));
    }

    @Test
    void busLibreApresFinDuVoyagePrecedentAccepte() {
        Voyage v = service.creer(ligne, bus, demain, LocalTime.of(12, 0));
        assertEquals(50, v.getPlacesDisponibles());
        assertEquals(Voyage.Statut.PROGRAMME, v.getStatut());
    }

    @Test
    void busEnMaintenanceRefuse() {
        bus.setStatut(Bus.Statut.MAINTENANCE);
        assertThrows(BusinessException.class, () -> service.creer(ligne, bus, demain, LocalTime.of(15, 0)));
    }

    @Test
    void voyageDansLePasseRefuse() {
        assertThrows(BusinessException.class,
                () -> service.creer(ligne, bus, LocalDate.of(2026, 11, 23), LocalTime.of(15, 0)));
    }
}
