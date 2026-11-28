package es.nekomori.controller;

import es.nekomori.dto.AuthDtos.*;
import es.nekomori.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioCreado registro(@Valid @RequestBody Registro datos) {
        return auth.registrar(datos);
    }

    @PostMapping("/login")
    public Token login(@Valid @RequestBody Login datos) {
        return auth.autenticar(datos);
    }
}
