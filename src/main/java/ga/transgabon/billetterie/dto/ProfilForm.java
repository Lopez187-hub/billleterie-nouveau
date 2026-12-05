package ga.transgabon.billetterie.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ProfilForm {
    @NotBlank(message = "Le nom est obligatoire.")
    private String nom;
    @NotBlank(message = "Le téléphone est obligatoire.")
    @Pattern(regexp = "^\\+241[0-9]{7,8}$", message = "Téléphone gabonais attendu : +241 suivi de 7 ou 8 chiffres.")
    private String telephone;
    /** Optionnel : laissé vide = mot de passe inchangé. */
    private String nouveauMotDePasse;
}
