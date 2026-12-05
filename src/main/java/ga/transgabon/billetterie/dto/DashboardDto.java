package ga.transgabon.billetterie.dto;

import ga.transgabon.billetterie.model.Voyage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.util.List;

@Getter @AllArgsConstructor
public class DashboardDto {
    private final List<Voyage> voyagesDuJour;
    private final int tauxRemplissageMoyen;
    private final BigDecimal recettesDuJour;
    private final BigDecimal recettesTotales;
    private final long nbReservations;
}
