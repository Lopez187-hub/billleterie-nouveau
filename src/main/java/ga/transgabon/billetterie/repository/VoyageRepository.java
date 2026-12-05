package ga.transgabon.billetterie.repository;

import ga.transgabon.billetterie.model.Voyage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VoyageRepository extends JpaRepository<Voyage, Long> {

    @Query("select v from Voyage v where v.ligne.villeDepart.id = :dep and v.ligne.villeArrivee.id = :arr "
         + "and v.dateDepart = :date and v.statut = :statut order by v.heureDepart")
    List<Voyage> rechercher(@Param("dep") Long dep, @Param("arr") Long arr,
                            @Param("date") LocalDate date, @Param("statut") Voyage.Statut statut);

    /** Verrou pessimiste : sérialise les réservations concurrentes sur un même voyage. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Voyage v where v.id = :id")
    Optional<Voyage> findByIdForUpdate(@Param("id") Long id);

    List<Voyage> findByDateDepartOrderByHeureDepart(LocalDate date);

    boolean existsByLigneIdAndDateDepart(Long ligneId, LocalDate dateDepart);

    List<Voyage> findAllByOrderByDateDepartDescHeureDepartDesc();

    List<Voyage> findByBusIdAndStatutNotAndDateDepartBetween(Long busId, Voyage.Statut statut,
                                                             LocalDate debut, LocalDate fin);
}
