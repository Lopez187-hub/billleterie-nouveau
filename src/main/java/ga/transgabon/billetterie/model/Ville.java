package ga.transgabon.billetterie.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor
public class Ville {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Le nom de la ville est obligatoire.")
    @Column(nullable = false, unique = true)
    private String nom;

    public Ville(String nom) { this.nom = nom; }
}
