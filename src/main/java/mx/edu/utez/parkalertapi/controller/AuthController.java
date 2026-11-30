package mx.edu.utez.parkalertapi.controller;

import jakarta.validation.Valid;
import mx.edu.utez.parkalertapi.dto.AuthDtos.LoginRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.RecoveryCodeRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UserResponse;
import mx.edu.utez.parkalertapi.dto.AuthDtos.VerifyCodeRequest;
import mx.edu.utez.parkalertapi.dto.CommonDtos.MessageResponse;
import mx.edu.utez.parkalertapi.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Envía por correo un código de 4 dígitos. */
    @PostMapping("/recovery-code")
    public MessageResponse requestRecoveryCode(@Valid @RequestBody RecoveryCodeRequest request) {
        return authService.requestRecoveryCode(request);
    }

    @PostMapping("/verify-code")
    public MessageResponse verifyCode(@Valid @RequestBody VerifyCodeRequest request) {
        return authService.verifyRecoveryCode(request);
    }
}
