package ga.transgabon.billetterie.service;

import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.Ville;
import ga.transgabon.billetterie.repository.VilleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VilleService {
    private final VilleRepository repository;

    public List<Ville> toutes() { return repository.findAllByOrderByNomAsc(); }

    public Ville trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException("Ville introuvable."));
    }

    public Ville enregistrer(Ville v) { return repository.save(v); }

    public void supprimer(Long id) { repository.deleteById(id); }
}
