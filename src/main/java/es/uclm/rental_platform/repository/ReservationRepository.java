package es.uclm.rental_platform.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import es.uclm.rental_platform.domain.Reservation;
import es.uclm.rental_platform.domain.ReservationStatus;

/** Persistencia y consultas de disponibilidad para reservas. */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("select count(r) > 0 from Reservation r where r.property.id = :propertyId "
            + "and r.status in :statuses and r.checkIn < :checkOut and r.checkOut > :checkIn")
    boolean existsOverlapping(@Param("propertyId") Long propertyId,
            @Param("checkIn") LocalDate checkIn, @Param("checkOut") LocalDate checkOut,
            @Param("statuses") List<ReservationStatus> statuses);

    List<Reservation> findByProperty_Owner_IdOrderByCheckInAsc(Long ownerId);

    List<Reservation> findByTenant_IdOrderByCheckInDesc(Long tenantId);

    List<Reservation> findByProperty_IdAndStatusIn(Long propertyId, List<ReservationStatus> statuses);
}
