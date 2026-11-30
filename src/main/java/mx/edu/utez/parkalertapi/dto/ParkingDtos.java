package mx.edu.utez.parkalertapi.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import mx.edu.utez.parkalertapi.entity.BillingType;
import mx.edu.utez.parkalertapi.entity.Parking;
import mx.edu.utez.parkalertapi.entity.ParkingType;

import java.math.BigDecimal;

/** Peticiones y respuestas de estacionamientos. */
public final class ParkingDtos {

    private ParkingDtos() {
    }

    /** Crear (POST) o editar (PUT) un estacionamiento. */
    public record ParkingRequest(
            Long ownerId,
            @NotBlank(message = "Ingresa el nombre del estacionamiento") @Size(max = 120) String title,
            ParkingType parkingType,
            @NotNull(message = "Selecciona la modalidad de cobro") BillingType billingType,
            @PositiveOrZero(message = "El precio no puede ser negativo") BigDecimal price,
            @NotNull @Min(value = 1, message = "Mínimo 1 lugar") @Max(value = 50, message = "Máximo 50 lugares") Integer totalSpots,
            @NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
            @NotNull @DecimalMin("-180") @DecimalMax("180") Double lng,
            @NotBlank(message = "Agrega una referencia visual") @Size(max = 400) String reference,
            @Size(max = 40) String availabilityLabel
    ) {
    }

    public record ParkingStatusRequest(
            @NotNull(message = "Indica si el lugar está abierto") Boolean isOpen
    ) {
    }

    public record ParkingSpotsRequest(
            @NotNull @Min(value = 0, message = "Los lugares libres no pueden ser negativos") Integer availableSpots
    ) {
    }

    public record ParkingResponse(
            Long id,
            Long ownerId,
            String ownerName,
            String title,
            ParkingType parkingType,
            BillingType billingType,
            BigDecimal price,
            int totalSpots,
            int availableSpots,
            boolean isOpen,
            double lat,
            double lng,
            String reference,
            String availabilityLabel,
            String updatedAt,
            Double distanceM
    ) {
        public static ParkingResponse from(Parking p, Double distanceMeters) {
            String ownerName = p.getOwner().getName() + (p.isStreet() ? " (Comunidad)" : "");
            return new ParkingResponse(
                    p.getId(),
                    p.getOwner().getId(),
                    ownerName,
                    p.getTitle(),
                    p.getParkingType(),
                    p.getBillingType(),
                    p.getPrice(),
                    p.getTotalSpots(),
                    p.getAvailableSpots(),
                    p.isOpen(),
                    p.getLat(),
                    p.getLng(),
                    p.getReference(),
                    p.getAvailabilityLabel(),
                    p.getUpdatedAt() == null ? null : p.getUpdatedAt().toString(),
                    distanceMeters
            );
        }
    }
}
