package ga.transgabon.billetterie.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter @Setter
public class VoyageForm {
    @NotNull(message = "La ligne est obligatoire.")
    private Long ligneId;
    @NotNull(message = "Le bus est obligatoire.")
    private Long busId;
    @NotNull(message = "La date est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDepart;
    @NotNull(message = "L'heure est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime heureDepart;
}
