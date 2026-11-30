package mx.edu.utez.parkalertapi.repository;

import jakarta.persistence.LockModeType;
import mx.edu.utez.parkalertapi.entity.Parking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParkingRepository extends JpaRepository<Parking, Long> {

    /** Lugares visibles para los conductores: abiertos y con al menos un cupo. */
    List<Parking> findByOpenTrueAndAvailableSpotsGreaterThan(int spots);

    List<Parking> findByOwnerIdOrderByUpdatedAtDesc(Long ownerId);

    /**
     * Bloquea la fila mientras dura la transacción para que dos conductores
     * no puedan tomar el último lugar al mismo tiempo.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Parking p where p.id = :id")
    Optional<Parking> findByIdForUpdate(@Param("id") Long id);
}
