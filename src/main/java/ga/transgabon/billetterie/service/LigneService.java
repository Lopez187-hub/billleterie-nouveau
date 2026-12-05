package ga.transgabon.billetterie.service;

import ga.transgabon.billetterie.dto.LigneForm;
import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.Ligne;
import ga.transgabon.billetterie.model.Ville;
import ga.transgabon.billetterie.repository.LigneRepository;
import ga.transgabon.billetterie.repository.VilleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LigneService {
    private final LigneRepository ligneRepository;
    private final VilleRepository villeRepository;

    public List<Ligne> toutes() { return ligneRepository.findAll(); }

    public Ligne trouver(Long id) {
        return ligneRepository.findById(id).orElseThrow(() -> new BusinessException("Ligne introuvable."));
    }

    /** Modifier le prix n'affecte pas les réservations existantes (prix conservé dans Reservation). */
    @Transactional
    public Ligne enregistrer(LigneForm f) {
        if (f.getVilleDepartId().equals(f.getVilleArriveeId())) {
            throw new BusinessException("Le départ et l'arrivée doivent être différents.");
        }
        Ligne l = f.getId() == null ? new Ligne() : trouver(f.getId());
        l.setVilleDepart(ville(f.getVilleDepartId()));
        l.setVilleArrivee(ville(f.getVilleArriveeId()));
        l.setPrix(f.getPrix());
        l.setDureeEstimee(f.getDureeEstimee());
        return ligneRepository.save(l);
    }

    public void supprimer(Long id) { ligneRepository.deleteById(id); }

    private Ville ville(Long id) {
        return villeRepository.findById(id).orElseThrow(() -> new BusinessException("Ville introuvable."));
    }
}
