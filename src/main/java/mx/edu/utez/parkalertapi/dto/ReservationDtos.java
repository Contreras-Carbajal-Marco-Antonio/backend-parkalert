package mx.edu.utez.parkalertapi.dto;

import jakarta.validation.constraints.NotNull;
import mx.edu.utez.parkalertapi.entity.BillingType;
import mx.edu.utez.parkalertapi.entity.Parking;
import mx.edu.utez.parkalertapi.entity.Reservation;
import mx.edu.utez.parkalertapi.entity.ReservationStatus;
import mx.edu.utez.parkalertapi.entity.User;

import java.math.BigDecimal;

/** Peticiones y respuestas de reservas. */
public final class ReservationDtos {

    private ReservationDtos() {
    }

    public record ReserveRequest(
            @NotNull(message = "Falta el cliente que reserva") Long clientId
    ) {
    }

    public record ReservationStatusRequest(
            @NotNull(message = "Indica el estado de la reserva") ReservationStatus status
    ) {
    }

    public record ReservationResponse(
            Long id,
            Long parkingId,
            String parkingTitle,
            Long ownerId,
            Long clientId,
            String clientName,
            String carModel,
            String carPlate,
            ReservationStatus status,
            BillingType billingType,
            BigDecimal price,
            String createdAt
    ) {
        public static ReservationResponse from(Reservation r) {
            Parking p = r.getParking();
            User c = r.getClient();
            return new ReservationResponse(
                    r.getId(),
                    p.getId(),
                    p.getTitle(),
                    p.getOwner().getId(),
                    c.getId(),
                    c.getName(),
                    c.getCarModel(),
                    c.getCarPlate(),
                    r.getStatus(),
                    p.getBillingType(),
                    p.getPrice(),
                    r.getCreatedAt() == null ? null : r.getCreatedAt().toString()
            );
        }
    }
}
