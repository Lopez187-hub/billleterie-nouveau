package ga.transgabon.billetterie.repository;

import ga.transgabon.billetterie.model.Ville;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VilleRepository extends JpaRepository<Ville, Long> {
    List<Ville> findAllByOrderByNomAsc();
}
