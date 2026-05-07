package co.com.springsecurity.api.exception;

import co.com.springsecurity.dto.ErrorDTO;
import co.com.springsecurity.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

/**
 * Manejador global de excepciones para la API.
 * Cada tipo de excepción se mapea al código HTTP correcto para que el cliente
 * pueda identificar el tipo de error sin ambigüedades.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    // 409 CONFLICT - El usuario que se intenta crear ya existe en la base de datos
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorDTO> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        ErrorDTO errorDTO = ErrorDTO.builder()
                .message(HttpStatus.CONFLICT.name())
                .details(ex.getMessage())
                .status(HttpStatus.CONFLICT.value())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDTO);
    }

    // 400 BAD_REQUEST - La contraseña no cumple con la política de seguridad
    @ExceptionHandler(WeakPasswordException.class)
    public ResponseEntity<ErrorDTO> handleWeakPassword(WeakPasswordException ex) {
        ErrorDTO errorDTO = ErrorDTO.builder()
                .message("PASSWORD_POLICY_VIOLATION")
                .details(ex.getMessage())
                .status(HttpStatus.BAD_REQUEST.value())
                .build();
        return ResponseEntity.badRequest().body(errorDTO);
    }

    // 401 UNAUTHORIZED - El refresh token es inválido, expirado o fue reutilizado
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ErrorDTO> handleInvalidRefreshToken(InvalidRefreshTokenException ex) {
        ErrorDTO errorDTO = ErrorDTO.builder()
                .message("INVALID_REFRESH_TOKEN")
                .details(ex.getMessage())
                .status(HttpStatus.UNAUTHORIZED.value())
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDTO);
    }

    // 401 UNAUTHORIZED - El access token fue revocado (logout)
    @ExceptionHandler(TokenRevokedException.class)
    public ResponseEntity<ErrorDTO> handleTokenRevoked(TokenRevokedException ex) {
        ErrorDTO errorDTO = ErrorDTO.builder()
                .message("TOKEN_REVOKED")
                .details(ex.getMessage())
                .status(HttpStatus.UNAUTHORIZED.value())
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDTO);
    }

    // 404 NOT_FOUND - El usuario no existe en la base de datos
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorDTO> handleUserNotFound(UserNotFoundException ex) {
        ErrorDTO errorDTO = ErrorDTO.builder()
                .message("USER_NOT_FOUND")
                .details(ex.getMessage())
                .status(HttpStatus.NOT_FOUND.value())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDTO);
    }

    // 401 UNAUTHORIZED - Credenciales de login incorrectas
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorDTO> handleBadCredentials(BadCredentialsException ex) {
        ErrorDTO errorDTO = ErrorDTO.builder()
                .message("BAD_CREDENTIALS")
                .details("Credenciales inválidas")
                .status(HttpStatus.UNAUTHORIZED.value())
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDTO);
    }

    // 400 BAD_REQUEST - Errores de validación de campos (@NotBlank, @Size, etc.)
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorDTO> handleWebExchangeBindException(WebExchangeBindException ex) {
        StringBuilder errorMessages = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errorMessages.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; ");
        });

        ErrorDTO errorDTO = ErrorDTO.builder()
                .message("VALIDATION_ERROR")
                .details(errorMessages.toString().trim())
                .status(HttpStatus.BAD_REQUEST.value())
                .build();

        return ResponseEntity.badRequest().body(errorDTO);
    }

    // 500 INTERNAL_SERVER_ERROR - Solo para errores inesperados que no son funcionales
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorDTO> handleRuntimeException(RuntimeException ex) {
        ErrorDTO errorDTO = ErrorDTO.builder()
                .message(HttpStatus.INTERNAL_SERVER_ERROR.name())
                .details(ex.getMessage())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .build();

        return ResponseEntity.internalServerError().body(errorDTO);
    }
}
