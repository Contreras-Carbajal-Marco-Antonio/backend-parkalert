package mx.edu.utez.parkalertapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import mx.edu.utez.parkalertapi.entity.User;

/** Peticiones y respuestas de autenticación y usuarios. */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "Ingresa tu correo") @Email(message = "Ingresa un correo válido") String email,
            @NotBlank(message = "Ingresa tu contraseña") String password
    ) {
    }

    public record RegisterRequest(
            @NotBlank(message = "Ingresa tu nombre completo") @Size(max = 120) String name,
            @NotBlank(message = "Ingresa tu correo") @Email(message = "Ingresa un correo válido") String email,
            @NotBlank(message = "Ingresa tu teléfono") @Size(max = 30) String phone,
            @NotBlank @Size(min = 4, max = 100, message = "La contraseña debe tener mínimo 4 caracteres") String password,
            @NotBlank @Pattern(regexp = "cliente|admin", message = "El rol debe ser cliente o admin") String role,
            @Size(max = 80) String carModel,
            @Size(max = 20) String carPlate,
            @Size(max = 120) String businessName
    ) {
    }

    public record RecoveryCodeRequest(
            @NotBlank(message = "Ingresa tu correo") @Email(message = "Ingresa un correo válido") String email
    ) {
    }

    public record VerifyCodeRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "\\d{4}", message = "El código debe tener 4 dígitos") String code
    ) {
    }

    public record ResetPasswordRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "\\d{4}", message = "El código debe tener 4 dígitos") String code,
            @NotBlank @Size(min = 4, max = 100, message = "La contraseña debe tener mínimo 4 caracteres") String newPassword
    ) {
    }

    public record UpdateVehicleRequest(
            @NotBlank(message = "Ingresa el modelo de tu auto") @Size(max = 80) String carModel,
            @NotBlank(message = "Ingresa las placas") @Size(max = 20) String carPlate
    ) {
    }

    /**
     * Datos editables del perfil. El vehículo es obligatorio para clientes
     * y el nombre del negocio para anfitriones.
     */
    public record UpdateProfileRequest(
            @NotBlank(message = "Ingresa tu nombre completo") @Size(max = 120) String name,
            @NotBlank(message = "Ingresa tu teléfono") @Size(max = 30) String phone,
            @Size(max = 80) String carModel,
            @Size(max = 20) String carPlate,
            @Size(max = 120) String businessName
    ) {
    }

    public record UserResponse(
            Long id,
            String name,
            String email,
            String phone,
            String role,
            String carModel,
            String carPlate,
            String businessName
    ) {
        public static UserResponse from(User u) {
            return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole(),
                    u.getCarModel(), u.getCarPlate(), u.getBusinessName());
        }
    }
}
