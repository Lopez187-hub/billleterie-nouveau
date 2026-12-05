package ga.transgabon.billetterie.repository;

import ga.transgabon.billetterie.model.Reservation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUtilisateurEmailOrderByDateReservationDesc(String email);

    List<Reservation> findByVoyageIdAndStatut(Long voyageId, Reservation.Statut statut);

    /** Recettes nettes (montants payés moins remboursements) depuis une date. Peut renvoyer null. */
    @Query("select sum(r.montantTotal - r.montantRembourse) from Reservation r where r.dateReservation >= :debut")
    BigDecimal recettesDepuis(@Param("debut") LocalDateTime debut);
}
