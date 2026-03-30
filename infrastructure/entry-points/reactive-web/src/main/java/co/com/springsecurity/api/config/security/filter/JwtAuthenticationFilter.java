package co.com.springsecurity.api.config.security.filter;

import co.com.springsecurity.api.config.security.jwt.JwtTokenProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.Objects;

import static java.util.Objects.nonNull;

/*
 WebFilter es una interfaz de Spring WebFlux que permite interceptar solicitudes HTTP antes de que lleguen a los controladores.
  Esto es útil para implementar características como autenticación, autorización, manejo de excepciones, etc.

 Este filtro intercepta las solicitudes entrantes y verifica si contienen un token JWT válido.
 Si el token es válido, extrae los datos para crear un Authentication que luego se almacena para poder seguir
 utilizando la información del usuario autenticado en el contexto de seguridad de la aplicación.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements WebFilter {
    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return resolveToken(exchange.getRequest())
                .filter(Objects::nonNull)
                .map(jwtTokenProvider::getAuthentication)
                .flatMap(auth -> chain.filter(exchange)
                        .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth)))
//                .onErrorResume(ExpiredJwtException.class, e -> handleJwtError(exchange, e))
                .onErrorResume(JwtException.class, e -> Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED)))
                .switchIfEmpty(Mono.defer(() -> {
                    // Si no hay token, simplemente continúa con la cadena de filtros, seria como para los controladores públicos
                    return chain.filter(exchange);
                }));
    }

    private Mono<String> resolveToken(ServerHttpRequest request) {
        String bearerToken = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        return nonNull(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)
                ? Mono.just(bearerToken.substring(BEARER_PREFIX.length()))
                : Mono.empty();
    }


//    Se usa para manejar errores específicos relacionados con JWT, como expiración o formato inválido.
//    Pero hay que tener en cuenta el comentario que escribi sobre la exposicion de información sensible
//    en el metodo writeJsonResponse
    private Mono<Void> handleJwtError(ServerWebExchange exchange, JwtException e) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> errorDetails = Map.of(
                "message", "Token de autenticación inválido o expirado",
                "details", e.getMessage(),
                "status", HttpStatus.UNAUTHORIZED.value()
        );

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorDetails);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException ex) {
            return Mono.error(ex); // Falla si la serialización del error falla
        }
    }
}