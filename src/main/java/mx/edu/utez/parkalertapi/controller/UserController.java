package mx.edu.utez.parkalertapi.controller;

import jakarta.validation.Valid;
import mx.edu.utez.parkalertapi.dto.AuthDtos.RegisterRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.ResetPasswordRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UpdateProfileRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UpdateVehicleRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UserResponse;
import mx.edu.utez.parkalertapi.dto.CommonDtos.MessageResponse;
import mx.edu.utez.parkalertapi.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    /** Registro de Cliente o Anfitrión. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /** Último paso de "¿Olvidaste tu contraseña?". */
    @PutMapping("/password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }

    /** Perfil: nombre, teléfono y vehículo. */
    @PutMapping("/{id}/perfil")
    public UserResponse updateProfile(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request) {
        return authService.updateProfile(id, request);
    }

    @PutMapping("/{id}/vehiculo")
    public UserResponse updateVehicle(@PathVariable Long id, @Valid @RequestBody UpdateVehicleRequest request) {
        return authService.updateVehicle(id, request);
    }
}
