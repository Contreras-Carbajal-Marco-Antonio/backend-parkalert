package mx.edu.utez.parkalertapi;

import mx.edu.utez.parkalertapi.dto.AuthDtos.LoginRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.RecoveryCodeRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.ResetPasswordRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UpdateProfileRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UserResponse;
import mx.edu.utez.parkalertapi.dto.AuthDtos.VerifyCodeRequest;
import mx.edu.utez.parkalertapi.dto.ParkingDtos.ParkingResponse;
import mx.edu.utez.parkalertapi.dto.ReservationDtos.ReservationResponse;
import mx.edu.utez.parkalertapi.exception.ApiException;
import mx.edu.utez.parkalertapi.service.AuthService;
import mx.edu.utez.parkalertapi.service.EmailService;
import mx.edu.utez.parkalertapi.service.ParkingService;
import mx.edu.utez.parkalertapi.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ParkAlertServiceTests {

    @Autowired AuthService authService;
    @Autowired ParkingService parkingService;
    @Autowired ReservationService reservationService;

    /** Se simula el SMTP para poder leer el código que se "envía". */
    @MockitoBean EmailService emailService;

    private UserResponse login(String email) {
        return authService.login(new LoginRequest(email, "123"));
    }

    private ParkingResponse parkingByTitle(String title) {
        return parkingService.listNearby(19.4326, -99.1332).stream()
                .filter(p -> p.title().equals(title))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void login_withDemoUser_andWrongPassword() {
        UserResponse user = login("CLIENTE@parkalert.mx");
        assertEquals("cliente", user.role());
        assertEquals("PZA-492-B", user.carPlate());

        ApiException error = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("cliente@parkalert.mx", "mala")));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatus());
    }

    @Test
    void updateProfile_changesNamePhoneAndVehicle() {
        UserResponse user = login("cliente@parkalert.mx");
        UserResponse updated = authService.updateProfile(user.id(),
                new UpdateProfileRequest("  Nuevo Nombre ", "7771234567", "Aveo gris", "abc-123", null));
        assertEquals("Nuevo Nombre", updated.name());
        assertEquals("7771234567", updated.phone());
        assertEquals("Aveo gris", updated.carModel());
        assertEquals("ABC-123", updated.carPlate());

        // Un cliente no puede dejar su vehículo vacío
        ApiException error = assertThrows(ApiException.class,
                () -> authService.updateProfile(user.id(), new UpdateProfileRequest("Nombre", "777", "", "", null)));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }

    @Test
    void updateProfile_ofHost_changesBusinessName() {
        UserResponse host = login("admin@parkalert.mx");
        UserResponse updated = authService.updateProfile(host.id(),
                new UpdateProfileRequest("Laura R.", "5550000000", null, null, "  Estacionamientos Norte "));
        assertEquals("Laura R.", updated.name());
        assertEquals("Estacionamientos Norte", updated.businessName());

        // Un anfitrión no puede dejar vacío el nombre de su negocio
        ApiException error = assertThrows(ApiException.class,
                () -> authService.updateProfile(host.id(), new UpdateProfileRequest("Laura", "555", null, null, " ")));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }

    @Test
    void nearby_isSortedByDistance() {
        List<ParkingResponse> list = parkingService.listNearby(19.4326, -99.1332);
        assertEquals(2, list.size());
        assertEquals("Cochera Techada Facultad", list.get(0).title());
        for (int i = 1; i < list.size(); i++) {
            assertTrue(list.get(i - 1).distanceM() <= list.get(i).distanceM());
        }
    }

    @Test
    void reserve_decrementsSpots_andReleaseRestoresThem() {
        UserResponse client = login("cliente@parkalert.mx");
        ParkingResponse cochera = parkingByTitle("Cochera Techada Facultad");
        assertEquals(3, cochera.availableSpots());

        ReservationResponse reservation = reservationService.reserve(cochera.id(), client.id());
        assertEquals(2, parkingService.get(cochera.id(), null, null).availableSpots());

        ApiException duplicated = assertThrows(ApiException.class,
                () -> reservationService.reserve(cochera.id(), client.id()));
        assertEquals(HttpStatus.CONFLICT, duplicated.getStatus());

        reservationService.release(reservation.id());
        assertEquals(3, parkingService.get(cochera.id(), null, null).availableSpots());
    }

    @Test
    void recoveryFlow_sendsCodeByEmail_andChangesPassword() {
        authService.requestRecoveryCode(new RecoveryCodeRequest("cliente@parkalert.mx"));

        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendRecoveryCode(eq("cliente@parkalert.mx"), eq("Carlos Mendoza"),
                codeCaptor.capture(), anyLong());
        String code = codeCaptor.getValue();
        assertNotNull(code);
        assertEquals(4, code.length());

        String wrong = code.equals("0000") ? "1111" : "0000";
        assertThrows(ApiException.class,
                () -> authService.verifyRecoveryCode(new VerifyCodeRequest("cliente@parkalert.mx", wrong)));

        authService.verifyRecoveryCode(new VerifyCodeRequest("cliente@parkalert.mx", code));
        authService.resetPassword(new ResetPasswordRequest("cliente@parkalert.mx", code, "nueva1234"));

        assertEquals("Carlos Mendoza",
                authService.login(new LoginRequest("cliente@parkalert.mx", "nueva1234")).name());
        // El código ya no sirve después de usarse
        assertThrows(ApiException.class,
                () -> authService.verifyRecoveryCode(new VerifyCodeRequest("cliente@parkalert.mx", code)));
    }
}
