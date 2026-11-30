package mx.edu.utez.parkalertapi.service;

import mx.edu.utez.parkalertapi.dto.CommonDtos.MessageResponse;
import mx.edu.utez.parkalertapi.dto.ReservationDtos.ReservationResponse;
import mx.edu.utez.parkalertapi.entity.Parking;
import mx.edu.utez.parkalertapi.entity.Reservation;
import mx.edu.utez.parkalertapi.entity.ReservationStatus;
import mx.edu.utez.parkalertapi.entity.User;
import mx.edu.utez.parkalertapi.exception.ApiException;
import mx.edu.utez.parkalertapi.repository.ParkingRepository;
import mx.edu.utez.parkalertapi.repository.ReservationRepository;
import mx.edu.utez.parkalertapi.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ParkingRepository parkingRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              ParkingRepository parkingRepository,
                              UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.parkingRepository = parkingRepository;
        this.userRepository = userRepository;
    }

    /** "¡Reservar lugar / Voy para allá!": descuenta un cupo y crea la reserva EN_CAMINO. */
    public ReservationResponse reserve(Long parkingId, Long clientId) {
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> ApiException.notFound("Cliente no encontrado"));
        if (reservationRepository.existsByParkingIdAndClientId(parkingId, clientId)) {
            throw ApiException.conflict("Ya tienes reservado este lugar");
        }

        // Bloqueo de la fila: evita que dos conductores tomen el último lugar a la vez
        Parking parking = parkingRepository.findByIdForUpdate(parkingId)
                .orElseThrow(() -> ApiException.notFound("Estacionamiento no encontrado"));
        if (!parking.isOpen() || parking.getAvailableSpots() <= 0) {
            throw ApiException.conflict("Sin lugares disponibles por ahora");
        }
        parking.setAvailableSpots(parking.getAvailableSpots() - 1);
        if (parking.getAvailableSpots() == 0 && parking.isStreet()) {
            parking.setOpen(false);
        }

        Reservation reservation = new Reservation();
        reservation.setParking(parking);
        reservation.setClient(client);
        reservation.setStatus(ReservationStatus.EN_CAMINO);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> listByClient(Long clientId) {
        return reservationRepository.findByClientIdOrderByCreatedAtDesc(clientId).stream()
                .map(ReservationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> listByOwner(Long ownerId) {
        return reservationRepository.findByParkingOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(ReservationResponse::from)
                .toList();
    }

    /** "Ya llegué al lugar" -> ESTACIONADO */
    public ReservationResponse updateStatus(Long id, ReservationStatus status) {
        Reservation reservation = find(id);
        reservation.setStatus(status);
        return ReservationResponse.from(reservation);
    }

    /** Cancelar, "Finalizar y salir" o "Dar salida (+1)": elimina la reserva y devuelve el cupo. */
    public MessageResponse release(Long id) {
        Reservation reservation = find(id);
        Parking parking = parkingRepository.findByIdForUpdate(reservation.getParking().getId())
                .orElseThrow(() -> ApiException.notFound("Estacionamiento no encontrado"));
        parking.setAvailableSpots(Math.min(parking.getTotalSpots(), parking.getAvailableSpots() + 1));
        parking.setOpen(true);
        reservationRepository.delete(reservation);
        return new MessageResponse("Cupo liberado", parking.getId());
    }

    private Reservation find(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Reserva no encontrada"));
    }
}
