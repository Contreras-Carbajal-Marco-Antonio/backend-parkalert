package mx.edu.utez.parkalertapi.controller;

import jakarta.validation.Valid;
import mx.edu.utez.parkalertapi.dto.CommonDtos.ItemsResponse;
import mx.edu.utez.parkalertapi.dto.CommonDtos.MessageResponse;
import mx.edu.utez.parkalertapi.dto.ReservationDtos.ReservationResponse;
import mx.edu.utez.parkalertapi.dto.ReservationDtos.ReservationStatusRequest;
import mx.edu.utez.parkalertapi.service.ReservationService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reservas")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /** GET /reservas?client_id=1 */
    @GetMapping
    public ItemsResponse<ReservationResponse> listByClient(@RequestParam("client_id") Long clientId) {
        return new ItemsResponse<>(reservationService.listByClient(clientId));
    }

    @PutMapping("/{id}")
    public ReservationResponse updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody ReservationStatusRequest request) {
        return reservationService.updateStatus(id, request.status());
    }

    /** Cancelar o finalizar: libera el cupo (+1). */
    @DeleteMapping("/{id}")
    public MessageResponse release(@PathVariable Long id) {
        return reservationService.release(id);
    }
}
