package ga.transgabon.billetterie.repository;

import ga.transgabon.billetterie.model.Ligne;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneRepository extends JpaRepository<Ligne, Long> {
}
