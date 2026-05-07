package co.com.springsecurity.model.revokedtoken.gateways;

import co.com.springsecurity.model.revokedtoken.RevokedToken;
import reactor.core.publisher.Mono;

/**
 * Gateway (puerto) para la persistencia de tokens revocados (blacklist).
 * Se usa para verificar si un access token fue revocado antes de que expire.
 */
public interface RevokedTokenRepository {
    // Guarda un token en la blacklist (se llama al hacer logout)
    Mono<RevokedToken> save(RevokedToken revokedToken);

    // Verifica si un token con cierto JTI está en la blacklist
    Mono<Boolean> existsByJti(String jti);
}

