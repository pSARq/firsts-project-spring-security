package co.com.springsecurity.model.refreshtoken.gateways;

import co.com.springsecurity.model.refreshtoken.RefreshToken;
import reactor.core.publisher.Mono;

/**
 * Gateway (puerto) para la persistencia de refresh tokens.
 * Permite guardar, buscar, y revocar tokens. Implementado en el adaptador JPA.
 */
public interface RefreshTokenRepository {
    // Guarda un nuevo refresh token en la base de datos
    Mono<RefreshToken> save(RefreshToken refreshToken);

    // Busca un refresh token por su id persistido (se usa para validar la sesión asociada al access token)
    Mono<RefreshToken> findById(String id);

    // Busca un refresh token por su hash (para validar al momento de refrescar)
    Mono<RefreshToken> findByTokenHash(String tokenHash);

    // Revoca todos los refresh tokens de una familia completa.
    // Se usa cuando se detecta reutilización de un token ya consumido (posible ataque)
    Mono<Void> revokeAllByTokenFamily(String tokenFamily);

    // Revoca todos los refresh tokens de un usuario (usado en logout global)
    Mono<Void> revokeAllByUserId(String userId);
}

