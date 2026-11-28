package es.nekomori.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

// Contrato JSON de las dos operaciones públicas de autenticación.
public final class AuthDtos {
    private AuthDtos() {}

    public record Registro(
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(max = 40) String nombreUsuario,
        @NotBlank @Size(min = 8, max = 72) String contrasena,
        @NotNull @Past LocalDate fechaNacimiento) {}

    public record Login(
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(max = 72) String contrasena) {}

    public record UsuarioCreado(Integer id, String nombreUsuario) {}
    public record Token(String token) {}
    public record ErrorApi(String mensaje) {}
}
