package ga.transgabon.billetterie.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class InscriptionForm {
    @NotBlank(message = "Le nom est obligatoire.")
    private String nom;
    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "Email invalide.")
    private String email;
    @NotBlank(message = "Le téléphone est obligatoire.")
    @Pattern(regexp = "^\\+241[0-9]{7,8}$", message = "Téléphone gabonais attendu : +241 suivi de 7 ou 8 chiffres.")
    private String telephone;
    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères.")
    private String motDePasse;
}
