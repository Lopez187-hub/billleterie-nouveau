package ga.transgabon.billetterie.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor
public class Utilisateur {
    public enum Role { CLIENT, AGENT, ADMIN }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nom;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String motDePasse;
    private String telephone;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Role role;
}
