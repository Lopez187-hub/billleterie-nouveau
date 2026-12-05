package ga.transgabon.billetterie.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor
public class Bus {
    public enum Statut { ACTIF, MAINTENANCE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "L'immatriculation est obligatoire.")
    @Column(nullable = false, unique = true)
    private String immatriculation;
    @Min(value = 1, message = "La capacité doit être d'au moins 1 place.")
    @Max(value = 100, message = "La capacité maximale est de 100 places.")
    private int capacite = 50;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Statut statut = Statut.ACTIF;
}
