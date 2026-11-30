package mx.edu.utez.parkalertapi.repository;

import mx.edu.utez.parkalertapi.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClientIdOrderByCreatedAtDesc(Long clientId);

    /** Reservas hechas sobre los estacionamientos de un anfitrión. */
    List<Reservation> findByParkingOwnerIdOrderByCreatedAtDesc(Long ownerId);

    boolean existsByParkingIdAndClientId(Long parkingId, Long clientId);

    @Modifying
    @Query("delete from Reservation r where r.parking.id = :parkingId")
    void deleteByParkingId(@Param("parkingId") Long parkingId);
}
