/*
package co.com.springsecurity.api.exception;

import co.com.springsecurity.dto.ErrorDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;


//TODO: revisar bien como funciona esta clase
@Component
@Order(-2)
public class GlobalJwtExceptionHandler implements WebExceptionHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (ex instanceof ExpiredJwtException) {
            ErrorDTO errorDTO = ErrorDTO.builder()
                    .message("Token expirado")
                    .code("TOKEN_EXPIRED")
                    .details("El token de autenticación ha expirado, inicie sesión nuevamente")
                    .status(HttpStatus.UNAUTHORIZED.value())
                    .build();
            return writeError(exchange, errorDTO, HttpStatus.UNAUTHORIZED);
        } else if (ex instanceof JwtException) {
            ErrorDTO errorDTO = ErrorDTO.builder()
                    .message("Token inválido")
                    .code("INVALID_TOKEN")
                    .details("El token de autenticación es inválido")
                    .status(HttpStatus.UNAUTHORIZED.value())
                    .build();
            return writeError(exchange, errorDTO, HttpStatus.UNAUTHORIZED);
        }
        return Mono.error(ex);
    }

    private Mono<Void> writeError(ServerWebExchange exchange, ErrorDTO errorDTO, HttpStatus status) {
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorDTO);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            exchange.getResponse().setStatusCode(status);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}*/
