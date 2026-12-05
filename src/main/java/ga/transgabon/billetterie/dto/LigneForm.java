package ga.transgabon.billetterie.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class LigneForm {
    private Long id;
    @NotNull(message = "La ville de départ est obligatoire.")
    private Long villeDepartId;
    @NotNull(message = "La ville d'arrivée est obligatoire.")
    private Long villeArriveeId;
    @NotNull(message = "Le prix est obligatoire.")
    @DecimalMin(value = "1", message = "Le prix doit être positif.")
    private BigDecimal prix;
    @NotNull(message = "La durée est obligatoire.")
    @Min(value = 1, message = "La durée doit être positive (en minutes).")
    private Integer dureeEstimee;
}
