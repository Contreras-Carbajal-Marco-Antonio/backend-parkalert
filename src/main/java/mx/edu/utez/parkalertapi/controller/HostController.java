package mx.edu.utez.parkalertapi.controller;

import mx.edu.utez.parkalertapi.dto.CommonDtos.ItemsResponse;
import mx.edu.utez.parkalertapi.dto.ParkingDtos.ParkingResponse;
import mx.edu.utez.parkalertapi.dto.ReservationDtos.ReservationResponse;
import mx.edu.utez.parkalertapi.service.ParkingService;
import mx.edu.utez.parkalertapi.service.ReservationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Panel del Anfitrión. */
@RestController
@RequestMapping("/api/v1/anfitrion/{ownerId}")
public class HostController {

    private final ParkingService parkingService;
    private final ReservationService reservationService;

    public HostController(ParkingService parkingService, ReservationService reservationService) {
        this.parkingService = parkingService;
        this.reservationService = reservationService;
    }

    @GetMapping("/espacios")
    public ItemsResponse<ParkingResponse> parkings(@PathVariable Long ownerId) {
        return new ItemsResponse<>(parkingService.listByOwner(ownerId));
    }

    @GetMapping("/reservas")
    public ItemsResponse<ReservationResponse> reservations(@PathVariable Long ownerId) {
        return new ItemsResponse<>(reservationService.listByOwner(ownerId));
    }
}
