package es.nekomori.controller;

import es.nekomori.dto.AuthDtos.ErrorApi;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorApi> negocio(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new ErrorApi(e.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorApi validacion(MethodArgumentNotValidException e) {
        var campo = e.getBindingResult().getFieldError();
        // No devolver los valores rechazados, podrían incluir una contraseña.
        return new ErrorApi(campo == null ? "Datos inválidos" : "Campo inválido: " + campo.getField());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorApi jsonInvalido() { return new ErrorApi("JSON o fecha inválidos"); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorApi conflicto() { return new ErrorApi("Conflicto de datos"); }
}
