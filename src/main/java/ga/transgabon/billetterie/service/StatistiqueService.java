package ga.transgabon.billetterie.service;

import ga.transgabon.billetterie.dto.DashboardDto;
import ga.transgabon.billetterie.model.Voyage;
import ga.transgabon.billetterie.repository.ReservationRepository;
import ga.transgabon.billetterie.repository.VoyageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatistiqueService {
    private final VoyageRepository voyageRepository;
    private final ReservationRepository reservationRepository;
    private final Clock clock;

    public DashboardDto tableauDeBord() {
        LocalDate today = LocalDate.now(clock);
        List<Voyage> voyages = voyageRepository.findByDateDepartOrderByHeureDepart(today);
        int taux = (int) Math.round(voyages.stream()
                .filter(v -> v.getStatut() != Voyage.Statut.ANNULE)
                .mapToInt(Voyage::getTauxRemplissage).average().orElse(0));
        BigDecimal jour = nz(reservationRepository.recettesDepuis(today.atStartOfDay()));
        BigDecimal total = nz(reservationRepository.recettesDepuis(LocalDateTime.of(2000, 1, 1, 0, 0)));
        return new DashboardDto(voyages, taux, jour, total, reservationRepository.count());
    }

    private static BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
