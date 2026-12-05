package ga.transgabon.billetterie.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity
@Getter @Setter @NoArgsConstructor
public class Voyage {
    public enum Statut { PROGRAMME, ANNULE, TERMINE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Ligne ligne;
    @ManyToOne(optional = false)
    private Bus bus;
    @Column(nullable = false)
    private LocalDate dateDepart;
    @Column(nullable = false)
    private LocalTime heureDepart;
    private int placesDisponibles;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Statut statut = Statut.PROGRAMME;

    public LocalDateTime getDebut() { return LocalDateTime.of(dateDepart, heureDepart); }

    public LocalDateTime getFin() { return getDebut().plusMinutes(ligne.getDureeEstimee()); }

    public int getTauxRemplissage() {
        int cap = bus.getCapacite();
        return cap == 0 ? 0 : (int) Math.round((cap - placesDisponibles) * 100.0 / cap);
    }
}
