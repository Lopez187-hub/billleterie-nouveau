package ga.transgabon.billetterie.service;

import ga.transgabon.billetterie.exception.BusinessException;
import ga.transgabon.billetterie.model.Bus;
import ga.transgabon.billetterie.repository.BusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BusService {
    private final BusRepository repository;

    public List<Bus> tous() { return repository.findAll(); }

    public List<Bus> actifs() { return repository.findByStatut(Bus.Statut.ACTIF); }

    public Bus trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException("Bus introuvable."));
    }

    public Bus enregistrer(Bus b) { return repository.save(b); }

    public void supprimer(Long id) { repository.deleteById(id); }
}
