package es.nekomori.service;

import es.nekomori.dto.AuthDtos.*;
import es.nekomori.model.Usuario;
import es.nekomori.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private UsuarioRepository usuarios;
    private JwtService jwt;
    private BCryptPasswordEncoder encoder;
    private AuthService auth;
    private LocalDate hoy;
    private static final String EMAIL = "neko@example.org";
    private static final String PASS = "PruebaNeko123!";

    @BeforeEach
    void preparar() {
        usuarios = mock(UsuarioRepository.class);
        jwt = mock(JwtService.class);
        encoder = new BCryptPasswordEncoder(4); // Solo para acelerar pruebas.
        auth = new AuthService(usuarios, encoder, jwt);
        hoy = LocalDate.now(ZoneId.of("Europe/Madrid"));
    }

    @Test
    void registraCon14AnosYHash() {
        Usuario guardado = mock(Usuario.class);
        when(guardado.getId()).thenReturn(7);
        when(guardado.getNombreUsuario()).thenReturn("Neko");
        when(usuarios.saveAndFlush(any(Usuario.class))).thenAnswer(i -> {
            Usuario u = i.getArgument(0);
            assertNotEquals(PASS, u.getContrasenaHash());
            assertTrue(encoder.matches(PASS, u.getContrasenaHash()));
            assertEquals(EMAIL, u.getEmail());
            return guardado;
        });
        assertEquals(7, auth.registrar(new Registro(EMAIL, "Neko", PASS, hoy.minusYears(14))).id());
        verify(usuarios).crearMascotaInicial(7);
    }

    @Test
    void rechazaMenor() {
        var e = assertThrows(ResponseStatusException.class, () ->
            auth.registrar(new Registro(EMAIL, "Neko", PASS, hoy.minusYears(14).plusDays(1))));
        assertEquals(400, e.getStatusCode().value());
        verifyNoInteractions(usuarios);
    }

    @Test
    void rechazaEmailDuplicado() {
        when(usuarios.existsByEmail(EMAIL)).thenReturn(true);
        var e = assertThrows(ResponseStatusException.class, () ->
            auth.registrar(new Registro(EMAIL, "Neko", PASS, hoy.minusYears(20))));
        assertEquals(409, e.getStatusCode().value());
        verify(usuarios, never()).saveAndFlush(any());
    }

    @Test
    void loginCorrecto() {
        Usuario u = mock(Usuario.class);
        when(u.getId()).thenReturn(7);
        when(u.getContrasenaHash()).thenReturn(encoder.encode(PASS));
        when(usuarios.findByEmail(EMAIL)).thenReturn(Optional.of(u));
        when(jwt.emitir(7)).thenReturn("token-de-prueba");
        assertEquals("token-de-prueba", auth.autenticar(new Login(EMAIL, PASS)).token());
    }

    @Test
    void loginContrasenaIncorrecta() {
        Usuario u = new Usuario();
        u.setContrasenaHash(encoder.encode(PASS));
        when(usuarios.findByEmail(EMAIL)).thenReturn(Optional.of(u));
        var e = assertThrows(ResponseStatusException.class, () -> auth.autenticar(new Login(EMAIL, "incorrecta")));
        assertEquals(401, e.getStatusCode().value());
        verifyNoInteractions(jwt);
    }

    @Test
    void loginUsuarioInexistente() {
        when(usuarios.findByEmail(EMAIL)).thenReturn(Optional.empty());
        var e = assertThrows(ResponseStatusException.class, () -> auth.autenticar(new Login(EMAIL, PASS)));
        assertEquals(401, e.getStatusCode().value());
        verifyNoInteractions(jwt);
    }
}
