package mx.edu.utez.parkalertapi.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * ParkAlert ya no maneja lugares en calle. Al arrancar se eliminan los que hayan quedado
 * en la base de datos (cualquier tipo distinto de PRIVADO), junto con sus reservas. Si no hay ninguno no hace nada.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class StreetParkingCleanup implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StreetParkingCleanup.class);

    private final JdbcTemplate jdbc;

    public StreetParkingCleanup(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        try {
            int reservations = jdbc.update(
                    "DELETE FROM reservas WHERE parking_id IN "
                            + "(SELECT id FROM estacionamientos WHERE parking_type <> 'PRIVADO')");
            int parkings = jdbc.update("DELETE FROM estacionamientos WHERE parking_type <> 'PRIVADO'");
            if (parkings > 0 || reservations > 0) {
                log.info("Lugares en calle eliminados: {} (con {} reservas)", parkings, reservations);
            }
        } catch (RuntimeException e) {
            // Una BD nueva o sin esas tablas no debe impedir que la API arranque
            log.warn("No se pudo revisar si había lugares en calle: {}", e.getMessage());
        }
    }
}
