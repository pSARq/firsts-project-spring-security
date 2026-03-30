package co.com.springsecurity.api.exception;

import co.com.springsecurity.dto.ErrorDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

@RestControllerAdvice
public class ApiExceptionHandler {

    //Excepciones generales
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorDTO> handleRuntimeException(RuntimeException ex) {
        ErrorDTO errorDTO = ErrorDTO.builder()
                .message(HttpStatus.INTERNAL_SERVER_ERROR.name())
                .details(ex.getMessage())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .build();

        return ResponseEntity.internalServerError().body(errorDTO);
    }

    //Excepciones de validación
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

}
