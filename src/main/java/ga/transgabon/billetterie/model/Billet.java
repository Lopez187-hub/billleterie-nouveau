package ga.transgabon.billetterie.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor
public class Billet {
    public enum Statut { VALIDE, ANNULE, EMBARQUE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Reservation reservation;
    @Column(nullable = false, unique = true)
    private String reference;
    private int numeroSiege;
    @Column(nullable = false)
    private String nomPassager;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Statut statut = Statut.VALIDE;
}
