package ga.transgabon.billetterie.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Getter @Setter @NoArgsConstructor
public class Ligne {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Ville villeDepart;
    @ManyToOne(optional = false)
    private Ville villeArrivee;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prix;
    /** Durée estimée en minutes. */
    @Column(nullable = false)
    private int dureeEstimee;

    public String getLibelle() {
        return villeDepart.getNom() + " → " + villeArrivee.getNom();
    }
}
