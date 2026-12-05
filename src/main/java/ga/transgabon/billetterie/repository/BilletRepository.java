package ga.transgabon.billetterie.repository;

import ga.transgabon.billetterie.model.Billet;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BilletRepository extends JpaRepository<Billet, Long> {
    Optional<Billet> findByReference(String reference);

    boolean existsByReference(String reference);

    @Query("select b.numeroSiege from Billet b where b.reservation.voyage.id = :voyageId and b.statut <> :annule")
    List<Integer> siegesOccupes(@Param("voyageId") Long voyageId, @Param("annule") Billet.Statut annule);
}
