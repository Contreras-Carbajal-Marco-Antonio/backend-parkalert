package mx.edu.utez.parkalertapi.service;

import mx.edu.utez.parkalertapi.dto.AuthDtos.LoginRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.RecoveryCodeRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.RegisterRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.ResetPasswordRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UpdateProfileRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UpdateVehicleRequest;
import mx.edu.utez.parkalertapi.dto.AuthDtos.UserResponse;
import mx.edu.utez.parkalertapi.dto.AuthDtos.VerifyCodeRequest;
import mx.edu.utez.parkalertapi.dto.CommonDtos.MessageResponse;
import mx.edu.utez.parkalertapi.entity.PasswordResetCode;
import mx.edu.utez.parkalertapi.entity.User;
import mx.edu.utez.parkalertapi.exception.ApiException;
import mx.edu.utez.parkalertapi.repository.PasswordResetCodeRepository;
import mx.edu.utez.parkalertapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordResetCodeRepository codeRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    private final long codeTtlMinutes;
    private final int maxAttempts;
    private final long resendSeconds;

    public AuthService(
            UserRepository userRepository,
            PasswordResetCodeRepository codeRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            @Value("${parkalert.recovery.code-ttl-minutes:15}") long codeTtlMinutes,
            @Value("${parkalert.recovery.max-attempts:5}") int maxAttempts,
            @Value("${parkalert.recovery.resend-seconds:60}") long resendSeconds
    ) {
        this.userRepository = userRepository;
        this.codeRepository = codeRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.codeTtlMinutes = codeTtlMinutes;
        this.maxAttempts = maxAttempts;
        this.resendSeconds = resendSeconds;
    }

    // ------------------------------------------------------------------
    // Login y registro
    // ------------------------------------------------------------------
    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        return userRepository.findByEmailIgnoreCase(normalize(request.email()))
                .filter(user -> passwordEncoder.matches(request.password(), user.getPasswordHash()))
                .map(UserResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
    }

    public UserResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("El correo ya está registrado");
        }
        boolean isClient = User.ROLE_CLIENTE.equals(request.role());
        if (isClient && (!StringUtils.hasText(request.carModel()) || !StringUtils.hasText(request.carPlate()))) {
            throw ApiException.badRequest("Ingresa el modelo y las placas de tu auto");
        }
        if (!isClient && !StringUtils.hasText(request.businessName())) {
            throw ApiException.badRequest("Ingresa el nombre de tu estacionamiento");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhone(request.phone().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        if (isClient) {
            user.setCarModel(request.carModel().trim());
            user.setCarPlate(request.carPlate().trim().toUpperCase(Locale.ROOT));
        } else {
            user.setBusinessName(request.businessName().trim());
        }
        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));
        user.setName(request.name().trim());
        user.setPhone(request.phone().trim());

        if (User.ROLE_CLIENTE.equals(user.getRole())) {
            String carModel = request.carModel() == null ? "" : request.carModel().trim();
            String carPlate = request.carPlate() == null ? "" : request.carPlate().trim().toUpperCase(Locale.ROOT);
            if (carModel.isEmpty() || carPlate.isEmpty()) {
                throw ApiException.badRequest("Ingresa el modelo y las placas de tu auto");
            }
            user.setCarModel(carModel);
            user.setCarPlate(carPlate);
        } else {
            String businessName = request.businessName() == null ? "" : request.businessName().trim();
            if (businessName.isEmpty()) {
                throw ApiException.badRequest("Ingresa el nombre de tu estacionamiento");
            }
            user.setBusinessName(businessName);
        }
        return UserResponse.from(user);
    }

    public UserResponse updateVehicle(Long userId, UpdateVehicleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));
        user.setCarModel(request.carModel().trim());
        user.setCarPlate(request.carPlate().trim().toUpperCase(Locale.ROOT));
        return UserResponse.from(user);
    }

    // ------------------------------------------------------------------
    // Recuperación de contraseña (código de 4 dígitos por correo)
    // ------------------------------------------------------------------

    /** Paso 1: genera el código, lo guarda cifrado y lo envía por SMTP. */
    public MessageResponse requestRecoveryCode(RecoveryCodeRequest request) {
        String email = normalize(request.email());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.notFound("No existe una cuenta con ese correo"));

        Instant now = Instant.now();
        PasswordResetCode entry = codeRepository.findByEmail(email).orElseGet(PasswordResetCode::new);
        if (entry.getSentAt() != null && entry.getSentAt().plusSeconds(resendSeconds).isAfter(now)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Ya te enviamos un código. Espera un minuto antes de pedir otro.");
        }

        String code = String.format("%04d", random.nextInt(10_000));
        entry.setEmail(email);
        entry.setCodeHash(passwordEncoder.encode(code));
        entry.setSentAt(now);
        entry.setExpiresAt(now.plus(codeTtlMinutes, ChronoUnit.MINUTES));
        entry.setAttempts(0);
        codeRepository.save(entry);

        // Si el correo falla se lanza una excepción y la transacción se revierte
        emailService.sendRecoveryCode(user.getEmail(), user.getName(), code, codeTtlMinutes);
        return new MessageResponse("Enviamos un código de 4 dígitos a " + email);
    }

    /** Paso 2: valida el código sin consumirlo. */
    @Transactional(noRollbackFor = ApiException.class)
    public MessageResponse verifyRecoveryCode(VerifyCodeRequest request) {
        checkCode(normalize(request.email()), request.code());
        return new MessageResponse("Código válido");
    }

    /** Paso 3: valida el código otra vez y cambia la contraseña. */
    @Transactional(noRollbackFor = ApiException.class)
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        String email = normalize(request.email());
        PasswordResetCode entry = checkCode(email, request.code());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.notFound("No existe una cuenta con ese correo"));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        codeRepository.delete(entry);
        return new MessageResponse("Contraseña restablecida");
    }

    /** Los intentos fallidos se guardan aunque se lance el error (noRollbackFor). */
    private PasswordResetCode checkCode(String email, String code) {
        PasswordResetCode entry = codeRepository.findByEmail(email)
                .orElseThrow(() -> ApiException.badRequest("Primero solicita un código de verificación"));
        if (entry.getExpiresAt().isBefore(Instant.now())) {
            throw ApiException.badRequest("El código expiró, solicita uno nuevo");
        }
        if (entry.getAttempts() >= maxAttempts) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Demasiados intentos. Solicita un código nuevo.");
        }
        if (!passwordEncoder.matches(code, entry.getCodeHash())) {
            entry.setAttempts(entry.getAttempts() + 1);
            codeRepository.save(entry);
            throw ApiException.badRequest("Código incorrecto");
        }
        return entry;
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
