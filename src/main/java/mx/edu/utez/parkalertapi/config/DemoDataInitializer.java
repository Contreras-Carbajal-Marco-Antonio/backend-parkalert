package mx.edu.utez.parkalertapi.config;

import mx.edu.utez.parkalertapi.entity.BillingType;
import mx.edu.utez.parkalertapi.entity.Parking;
import mx.edu.utez.parkalertapi.entity.Reservation;
import mx.edu.utez.parkalertapi.entity.ReservationStatus;
import mx.edu.utez.parkalertapi.entity.User;
import mx.edu.utez.parkalertapi.repository.ParkingRepository;
import mx.edu.utez.parkalertapi.repository.ReservationRepository;
import mx.edu.utez.parkalertapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Inserta los datos del prototipo cuando la BD está vacía.
 * Usuarios demo (contraseña 123): cliente@parkalert.mx, admin@parkalert.mx
 */
@Component
@ConditionalOnProperty(name = "parkalert.seed-demo-data", havingValue = "true")
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final UserRepository userRepository;
    private final ParkingRepository parkingRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(UserRepository userRepository,
                               ParkingRepository parkingRepository,
                               ReservationRepository reservationRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.parkingRepository = parkingRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        User carlos = client("Carlos Mendoza", "cliente@parkalert.mx", "55-1234-5678", "Nissan Versa Gris", "PZA-492-B");
        User laura = new User();
        laura.setName("Laura Ramírez");
        laura.setEmail("admin@parkalert.mx");
        laura.setPhone("55-9876-5432");
        laura.setPasswordHash(passwordEncoder.encode("123"));
        laura.setRole(User.ROLE_ADMIN);
        laura.setBusinessName("Estacionamientos Centro Sur");
        userRepository.save(laura);
        client("Ana Sofía", "ana@parkalert.mx", "55-1111-2222", "Kia Rio Azul", "ANA-101-C");
        client("Miguel Torres", "miguel@parkalert.mx", "55-3333-4444", "Mazda 3 Rojo", "MTR-303-D");
        User roberto = client("Roberto Gómez", "roberto@parkalert.mx", "55-5555-6666", "VW Jetta Blanco", "MKL-812-A");

        Parking cochera = parking(laura, "Cochera Techada Facultad", BillingType.POR_HORA,
                25, 5, 3, 19.4331, -99.1328, "Portón blanco frente a puerta 2 de Ingeniería. Vigilancia 24h.");
        parking(laura, "Pensión Juárez (Tarifa Única)", BillingType.TIEMPO_LIBRE,
                60, 8, 2, 19.4318, -99.1345, "Patio amplio junto a cafetería. Tiempo libre todo el día.");

        // Roberto ya va en camino a la Cochera Techada (por eso tiene 3 de 5 libres)
        Reservation reservation = new Reservation();
        reservation.setParking(cochera);
        reservation.setClient(roberto);
        reservation.setStatus(ReservationStatus.EN_CAMINO);
        reservationRepository.save(reservation);

        log.info("Datos demo creados: {} usuarios, {} estacionamientos (contraseña: 123). Cliente principal: {}",
                userRepository.count(), parkingRepository.count(), carlos.getEmail());
    }

    private User client(String name, String email, String phone, String carModel, String carPlate) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode("123"));
        user.setRole(User.ROLE_CLIENTE);
        user.setCarModel(carModel);
        user.setCarPlate(carPlate);
        return userRepository.save(user);
    }

    private Parking parking(User owner, String title, BillingType billing, int price,
                            int total, int available, double lat, double lng, String reference) {
        Parking p = new Parking();
        p.setOwner(owner);
        p.setTitle(title);
        p.setBillingType(billing);
        p.setPrice(BigDecimal.valueOf(price));
        p.setTotalSpots(total);
        p.setAvailableSpots(available);
        p.setOpen(true);
        p.setLat(lat);
        p.setLng(lng);
        p.setReference(reference);
        return parkingRepository.save(p);
    }
}
