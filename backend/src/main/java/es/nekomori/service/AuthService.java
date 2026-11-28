package es.nekomori.service;

import es.nekomori.dto.AuthDtos.*;
import es.nekomori.model.Usuario;
import es.nekomori.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwords;
    private final JwtService jwt;
    private final String hashFicticio;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwords, JwtService jwt) {
        this.usuarios = usuarios;
        this.passwords = passwords;
        this.jwt = jwt;
        this.hashFicticio = passwords.encode("NoEsUnaCuentaReal-123");
    }

    @Transactional
    public UsuarioCreado registrar(Registro datos) {
        LocalDate hoy = LocalDate.now(ZoneId.of("Europe/Madrid"));
        if (datos.fechaNacimiento() == null || datos.fechaNacimiento().isAfter(hoy.minusYears(14))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes tener al menos 14 años");
        }
        if (datos.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contraseña demasiado larga (máximo 72 bytes)");
        }
        String email = datos.email().strip().toLowerCase(Locale.ROOT);
        String nombre = datos.nombreUsuario().strip();
        if (usuarios.existsByEmail(email) || usuarios.existsByNombreUsuario(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email o nombre de usuario ya registrado");
        }
        Usuario u = new Usuario();
        u.setEmail(email);
        u.setNombreUsuario(nombre);
        u.setContrasenaHash(passwords.encode(datos.contrasena()));
        u.setFechaNacimiento(datos.fechaNacimiento());
        Usuario guardado = usuarios.saveAndFlush(u);
        usuarios.crearMascotaInicial(guardado.getId());
        // Ambos INSERT se confirman juntos o se deshacen juntos.
        return new UsuarioCreado(guardado.getId(), guardado.getNombreUsuario());
    }

    @Transactional(readOnly = true)
    public Token autenticar(Login datos) {
        String email = datos.email().strip().toLowerCase(Locale.ROOT);
        if (datos.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw credencialesIncorrectas();
        }
        Usuario u = usuarios.findByEmail(email).orElse(null);
        boolean coincide = passwords.matches(datos.contrasena(),
                u == null ? hashFicticio : u.getContrasenaHash());
        if (u == null || !coincide) throw credencialesIncorrectas();
        return new Token(jwt.emitir(u.getId()));
    }

    private ResponseStatusException credencialesIncorrectas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos");
    }
}
