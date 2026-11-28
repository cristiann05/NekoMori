package es.nekomori;

import es.nekomori.config.SecurityConfig;
import es.nekomori.controller.AuthController;
import es.nekomori.controller.HealthController;
import es.nekomori.dto.AuthDtos.*;
import es.nekomori.service.AuthService;
import es.nekomori.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({AuthController.class, HealthController.class})
@Import({SecurityConfig.class, JwtService.class})
// Clave exclusiva para pruebas automatizadas. Nunca usar en despliegue.
@TestPropertySource(properties = "nekomori.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
class AuthWebTest {
    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @Autowired JwtDecoder decoder;
    @MockBean AuthService auth;

    @Test
    void registroPublico201() throws Exception {
        when(auth.registrar(any())).thenReturn(new UsuarioCreado(1, "Neko"));
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"email":"neko@example.org","nombreUsuario":"Neko","contrasena":"Prueba123!","fechaNacimiento":"2000-01-01"}
                """))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.contrasenaHash").doesNotExist());
    }

    @Test
    void registroInvalido400() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void loginPublico200() throws Exception {
        when(auth.autenticar(any())).thenReturn(new Token("jwt-de-prueba"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"email":"neko@example.org","contrasena":"Prueba123!"}
                """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token").value("jwt-de-prueba"));
    }

    @Test
    void rutaPrivadaSinToken401() throws Exception {
        mvc.perform(get("/api/mascota")).andExpect(status().isUnauthorized());
    }

    @Test
    void rutaPrivadaTokenInvalido401() throws Exception {
        mvc.perform(get("/api/mascota").header("Authorization", "Bearer invalido"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtRealFirmadoYVerificable() {
        var token = decoder.decode(jwt.emitir(42));
        assertEquals("42", token.getSubject());
        assertEquals(3600, token.getExpiresAt().getEpochSecond() - token.getIssuedAt().getEpochSecond());
    }
}
