package co.com.springsecurity.api.config.security.filter;

import co.com.springsecurity.api.config.security.jwt.JwtTokenProvider;
import co.com.springsecurity.exception.TokenRevokedException;
import co.com.springsecurity.model.revokedtoken.gateways.RevokedTokenRepository;
import co.com.springsecurity.usecase.refreshtoken.RefreshTokenUseCase;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Objects;

import static java.util.Objects.nonNull;

/*
 WebFilter es una interfaz de Spring WebFlux que permite interceptar solicitudes HTTP antes de que lleguen a los controladores.
 Este filtro intercepta las solicitudes entrantes y verifica si contienen un token JWT válido.
 Ahora también verifica si el token fue revocado (logout) consultando la blacklist en BD.
 Si el token es válido y no está revocado, se establece la autenticación en el contexto de seguridad.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements WebFilter {
    private final JwtTokenProvider jwtTokenProvider;
    // Repositorio de tokens revocados para verificar blacklist en cada request
    private final RevokedTokenRepository revokedTokenRepository;
    private final RefreshTokenUseCase refreshTokenUseCase;

    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return resolveToken(exchange.getRequest())
                .filter(Objects::nonNull)
                // Verificar si el token está en la blacklist y que siga vinculado al refresh token activo.
                .flatMap(token -> checkBlacklist(token)
                        .then(checkRefreshSession(token))
                        .then(Mono.defer(() -> chain.filter(exchange)
                                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(
                                        jwtTokenProvider.getAuthentication(token))))
                                .thenReturn(Boolean.TRUE)))
                .defaultIfEmpty(Boolean.FALSE)
                .flatMap(requestHandled -> requestHandled ? Mono.empty() : chain.filter(exchange))
                .onErrorResume(TokenRevokedException.class, e -> Mono.error(
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token revocado")))
                .onErrorResume(JwtException.class, e -> Mono.error(
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED)));
    }

    private Mono<String> resolveToken(ServerHttpRequest request) {
        String bearerToken = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        return nonNull(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)
                ? Mono.just(bearerToken.substring(BEARER_PREFIX.length()))
                : Mono.empty();
    }

    /**
     * Verifica si el token está en la blacklist (fue revocado por logout).
     * Si está revocado, lanza TokenRevokedException para rechazar la request.
     */
    private Mono<Void> checkBlacklist(String token) {
        try {
            String jti = jwtTokenProvider.extractJti(token);
            if (jti == null) {
                return Mono.empty(); // Tokens sin JTI pasan (compatibilidad hacia atrás)
            }
            return revokedTokenRepository.existsByJti(jti)
                    .flatMap(isRevoked -> {
                        if (Boolean.TRUE.equals(isRevoked)) {
                            return Mono.error(new TokenRevokedException("El token ha sido revocado"));
                        }
                        return Mono.empty();
                    });
        } catch (JwtException e) {
            // Si no se puede extraer el JTI (token corrupto), dejamos que falle en getAuthentication
            return Mono.empty();
        }
    }

    /**
     * Verifica que el access token siga asociado a un refresh token activo.
     * Si el refresh token ya fue usado en una rotación o fue revocado por logout,
     * este access token deja de ser válido inmediatamente.
     */
    private Mono<Void> checkRefreshSession(String token) {
        try {
            String refreshTokenId = jwtTokenProvider.extractRefreshTokenId(token);
            if (refreshTokenId == null || refreshTokenId.isBlank()) {
                return Mono.error(new TokenRevokedException("El token no está asociado a una sesión válida"));
            }

            return refreshTokenUseCase.isAccessSessionActive(refreshTokenId)
                    .flatMap(isActive -> Boolean.TRUE.equals(isActive)
                            ? Mono.empty()
                            : Mono.error(new TokenRevokedException("La sesión del token ya no está activa")));
        } catch (JwtException e) {
            return Mono.empty();
        }
    }
}