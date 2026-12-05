package ga.transgabon.billetterie.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor
public class Reservation {
    public enum Statut { CONFIRMEE, ANNULEE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Utilisateur utilisateur;
    @ManyToOne(optional = false)
    private Voyage voyage;
    private LocalDateTime dateReservation;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Statut statut = Statut.CONFIRMEE;
    /** Prix de la ligne au moment de la réservation (conservé). */
    @Column(precision = 12, scale = 2)
    private BigDecimal prixUnitaire;
    @Column(precision = 12, scale = 2)
    private BigDecimal montantTotal;
    @Column(precision = 12, scale = 2)
    private BigDecimal montantRembourse = BigDecimal.ZERO;
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Billet> billets = new ArrayList<>();
}
