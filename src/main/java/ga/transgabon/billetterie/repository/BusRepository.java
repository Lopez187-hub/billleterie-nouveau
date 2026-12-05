package ga.transgabon.billetterie.repository;

import ga.transgabon.billetterie.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BusRepository extends JpaRepository<Bus, Long> {
    List<Bus> findByStatut(Bus.Statut statut);
}
