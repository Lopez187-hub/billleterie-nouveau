package ga.transgabon.billetterie.service;

import ga.transgabon.billetterie.dto.InscriptionForm;
import ga.transgabon.billetterie.dto.ProfilForm;
import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.Utilisateur;
import ga.transgabon.billetterie.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UtilisateurService implements UserDetailsService {

    private final UtilisateurRepository repository;
    private final PasswordEncoder encoder;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur u = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + email));
        return User.withUsername(u.getEmail()).password(u.getMotDePasse()).roles(u.getRole().name()).build();
    }

    @Transactional
    public Utilisateur inscrire(InscriptionForm f) {
        return creer(f.getNom(), f.getEmail(), f.getMotDePasse(), f.getTelephone(), Utilisateur.Role.CLIENT);
    }

    @Transactional
    public Utilisateur creer(String nom, String email, String motDePasse, String tel, Utilisateur.Role role) {
        if (repository.existsByEmail(email)) {
            throw new BusinessException("Un compte existe déjà avec cet email.");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setEmail(email);
        u.setMotDePasse(encoder.encode(motDePasse));
        u.setTelephone(tel);
        u.setRole(role);
        return repository.save(u);
    }

    public Utilisateur parEmail(String email) {
        return repository.findByEmail(email).orElseThrow(() -> new BusinessException("Utilisateur introuvable."));
    }

    @Transactional
    public void modifierProfil(String email, ProfilForm f) {
        Utilisateur u = parEmail(email);
        u.setNom(f.getNom());
        u.setTelephone(f.getTelephone());
        String mdp = f.getNouveauMotDePasse();
        if (mdp != null && !mdp.isBlank()) {
            if (mdp.length() < 6) {
                throw new BusinessException("Le mot de passe doit contenir au moins 6 caractères.");
            }
            u.setMotDePasse(encoder.encode(mdp));
        }
        repository.save(u);
    }
}
