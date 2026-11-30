package mx.edu.utez.parkalertapi.controller;

import jakarta.validation.Valid;
import mx.edu.utez.parkalertapi.dto.CommonDtos.ItemsResponse;
import mx.edu.utez.parkalertapi.dto.CommonDtos.MessageResponse;
import mx.edu.utez.parkalertapi.dto.ParkingDtos.ParkingRequest;
import mx.edu.utez.parkalertapi.dto.ParkingDtos.ParkingResponse;
import mx.edu.utez.parkalertapi.dto.ParkingDtos.ParkingSpotsRequest;
import mx.edu.utez.parkalertapi.dto.ParkingDtos.ParkingStatusRequest;
import mx.edu.utez.parkalertapi.dto.ReservationDtos.ReservationResponse;
import mx.edu.utez.parkalertapi.dto.ReservationDtos.ReserveRequest;
import mx.edu.utez.parkalertapi.service.ParkingService;
import mx.edu.utez.parkalertapi.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/estacionamientos")
public class ParkingController {

    private final ParkingService parkingService;
    private final ReservationService reservationService;

    public ParkingController(ParkingService parkingService, ReservationService reservationService) {
        this.parkingService = parkingService;
        this.reservationService = reservationService;
    }

    /** GET /estacionamientos?lat=19.43&lng=-99.13 */
    @GetMapping
    public ItemsResponse<ParkingResponse> listNearby(@RequestParam(required = false) Double lat,
                                                     @RequestParam(required = false) Double lng) {
        return new ItemsResponse<>(parkingService.listNearby(lat, lng));
    }

    @GetMapping("/{id}")
    public ParkingResponse get(@PathVariable Long id,
                               @RequestParam(required = false) Double lat,
                               @RequestParam(required = false) Double lng) {
        return parkingService.get(id, lat, lng);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingResponse create(@Valid @RequestBody ParkingRequest request) {
        return parkingService.create(request);
    }

    @PutMapping("/{id}")
    public ParkingResponse update(@PathVariable Long id, @Valid @RequestBody ParkingRequest request) {
        return parkingService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        return parkingService.delete(id);
    }

    @PutMapping("/{id}/estado")
    public ParkingResponse setStatus(@PathVariable Long id, @Valid @RequestBody ParkingStatusRequest request) {
        return parkingService.setOpen(id, request.isOpen());
    }

    @PutMapping("/{id}/cupos")
    public ParkingResponse setSpots(@PathVariable Long id, @Valid @RequestBody ParkingSpotsRequest request) {
        return parkingService.setAvailableSpots(id, request.availableSpots());
    }

    @PutMapping("/{id}/reservar")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(@PathVariable Long id, @Valid @RequestBody ReserveRequest request) {
        return reservationService.reserve(id, request.clientId());
    }
}
