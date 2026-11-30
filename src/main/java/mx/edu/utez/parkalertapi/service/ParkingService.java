package mx.edu.utez.parkalertapi.service;

import mx.edu.utez.parkalertapi.dto.CommonDtos.MessageResponse;
import mx.edu.utez.parkalertapi.dto.ParkingDtos.ParkingRequest;
import mx.edu.utez.parkalertapi.dto.ParkingDtos.ParkingResponse;
import mx.edu.utez.parkalertapi.entity.BillingType;
import mx.edu.utez.parkalertapi.entity.Parking;
import mx.edu.utez.parkalertapi.entity.ParkingType;
import mx.edu.utez.parkalertapi.entity.User;
import mx.edu.utez.parkalertapi.exception.ApiException;
import mx.edu.utez.parkalertapi.repository.ParkingRepository;
import mx.edu.utez.parkalertapi.repository.ReservationRepository;
import mx.edu.utez.parkalertapi.repository.UserRepository;
import mx.edu.utez.parkalertapi.util.GeoUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class ParkingService {

    private final ParkingRepository parkingRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public ParkingService(ParkingRepository parkingRepository,
                          ReservationRepository reservationRepository,
                          UserRepository userRepository) {
        this.parkingRepository = parkingRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    /** Lugares abiertos con cupo, del más cercano al más lejano. */
    @Transactional(readOnly = true)
    public List<ParkingResponse> listNearby(Double lat, Double lng) {
        return parkingRepository.findByOpenTrueAndAvailableSpotsGreaterThan(0).stream()
                .map(p -> ParkingResponse.from(p, GeoUtils.distanceMeters(lat, lng, p.getLat(), p.getLng())))
                .sorted(Comparator
                        .comparing(ParkingResponse::distanceM, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(ParkingResponse::updatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ParkingResponse get(Long id, Double lat, Double lng) {
        Parking p = find(id);
        return ParkingResponse.from(p, GeoUtils.distanceMeters(lat, lng, p.getLat(), p.getLng()));
    }

    @Transactional(readOnly = true)
    public List<ParkingResponse> listByOwner(Long ownerId) {
        return parkingRepository.findByOwnerIdOrderByUpdatedAtDesc(ownerId).stream()
                .map(p -> ParkingResponse.from(p, null))
                .toList();
    }

    /** Publicar cochera (anfitrión) o lugar en calle (cliente). */
    public ParkingResponse create(ParkingRequest request) {
        if (request.ownerId() == null) throw ApiException.badRequest("Falta el usuario que publica");
        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));

        BillingType billing = request.billingType();
        ParkingType type = request.parkingType() != null ? request.parkingType() : typeFor(billing);

        Parking p = new Parking();
        p.setOwner(owner);
        p.setTitle(request.title().trim());
        p.setParkingType(type);
        p.setBillingType(billing);
        p.setPrice(priceFor(billing, request.price()));
        p.setTotalSpots(request.totalSpots());
        p.setAvailableSpots(request.totalSpots());
        p.setOpen(true);
        p.setLat(request.lat());
        p.setLng(request.lng());
        p.setReference(request.reference().trim());
        p.setAvailabilityLabel(trimToNull(request.availabilityLabel()));
        return ParkingResponse.from(parkingRepository.save(p), null);
    }

    /** Editar: mismas reglas que el prototipo (si los cupos quedan en 0 se reinician a la capacidad). */
    public ParkingResponse update(Long id, ParkingRequest request) {
        Parking p = find(id);
        BillingType billing = request.billingType();
        int total = request.totalSpots();
        int available = Math.min(p.getAvailableSpots(), total);

        p.setTitle(request.title().trim());
        p.setBillingType(billing);
        p.setParkingType(typeFor(billing));
        p.setPrice(priceFor(billing, request.price()));
        p.setTotalSpots(total);
        p.setAvailableSpots(available == 0 ? total : available);
        p.setLat(request.lat());
        p.setLng(request.lng());
        p.setReference(request.reference().trim());
        return ParkingResponse.from(parkingRepository.saveAndFlush(p), null);
    }

    public MessageResponse delete(Long id) {
        Parking p = find(id);
        reservationRepository.deleteByParkingId(id);
        parkingRepository.delete(p);
        return new MessageResponse("Publicación eliminada correctamente");
    }

    /** Interruptor LIBRE / OCUPADO. */
    public ParkingResponse setOpen(Long id, boolean open) {
        Parking p = find(id);
        p.setOpen(open);
        if (open && p.getAvailableSpots() == 0) p.setAvailableSpots(1);
        return ParkingResponse.from(parkingRepository.saveAndFlush(p), null);
    }

    /** Botones [-] / [+] de lugares libres. */
    public ParkingResponse setAvailableSpots(Long id, int spots) {
        Parking p = find(id);
        if (spots < 0 || spots > p.getTotalSpots()) {
            throw ApiException.badRequest("Los lugares libres deben estar entre 0 y " + p.getTotalSpots());
        }
        p.setAvailableSpots(spots);
        p.setOpen(spots > 0);
        return ParkingResponse.from(parkingRepository.saveAndFlush(p), null);
    }

    private Parking find(Long id) {
        return parkingRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Estacionamiento no encontrado"));
    }

    private static ParkingType typeFor(BillingType billing) {
        return billing == BillingType.GRATIS ? ParkingType.CALLE : ParkingType.PRIVADO;
    }

    private static BigDecimal priceFor(BillingType billing, BigDecimal price) {
        if (billing == BillingType.GRATIS || price == null) return BigDecimal.ZERO;
        return price;
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
