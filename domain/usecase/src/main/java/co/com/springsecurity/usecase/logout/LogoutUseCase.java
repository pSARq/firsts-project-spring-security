package co.com.springsecurity.usecase.logout;

import co.com.springsecurity.model.revokedtoken.RevokedToken;
import co.com.springsecurity.model.revokedtoken.gateways.RevokedTokenRepository;
import co.com.springsecurity.usecase.refreshtoken.RefreshTokenUseCase;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Caso de uso para el logout del usuario.
 * Al hacer logout se realizan dos acciones:
 * 1. Se agrega el access token actual a la blacklist para que sea rechazado inmediatamente
 * 2. Se revocan todos los refresh tokens del usuario para que no pueda obtener nuevos access tokens
 *
 * Nota: se delega la revocación de refresh tokens a RefreshTokenUseCase para centralizar
 * toda la lógica de gestión de refresh tokens en un solo caso de uso (responsabilidad única).
 */
@RequiredArgsConstructor
public class LogoutUseCase {
    private final RevokedTokenRepository revokedTokenRepository;
    // Se usa RefreshTokenUseCase en vez del repositorio directo para centralizar la lógica de refresh tokens
    private final RefreshTokenUseCase refreshTokenUseCase;

    /**
     * Ejecuta el logout: blacklistea el access token y revoca todos los refresh tokens del usuario
     * @param jti Identificador único del access token (JWT ID)
     * @param accessTokenExpiry Fecha de expiración del access token (para limpiar la blacklist después)
     * @param userId Id interno del usuario que hace logout
     */
    public Mono<Void> execute(String jti, Instant accessTokenExpiry, String userId) {
        // Paso 1: Agregar el access token a la blacklist para invalidarlo inmediatamente
        RevokedToken revokedToken = RevokedToken.builder()
                .jti(jti)
                .expiresAt(accessTokenExpiry)
                .revokedAt(Instant.now())
                .build();

        // Paso 2: Revocar todos los refresh tokens del usuario a través del caso de uso centralizado
        return revokedTokenRepository.save(revokedToken)
                .then(refreshTokenUseCase.revokeAllUserTokens(userId));
    }
}

