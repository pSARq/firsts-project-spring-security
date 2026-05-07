package co.com.springsecurity.usecase.refreshtoken;

import co.com.springsecurity.exception.InvalidRefreshTokenException;
import co.com.springsecurity.model.refreshtoken.RefreshToken;
import co.com.springsecurity.model.refreshtoken.gateways.RefreshTokenRepository;
import co.com.springsecurity.records.RefreshTokenSession;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * Caso de uso para manejar la rotación de refresh tokens.
 * Implementa las siguientes protecciones:
 * - Rotación: cada vez que se usa un refresh token, se invalida y se genera uno nuevo
 * - Reuse detection: si se intenta reutilizar un token ya consumido, se revoca toda la familia
 * - Expiración absoluta de sesión: después de X horas desde el login, no se permite más rotación
 */
@RequiredArgsConstructor
public class RefreshTokenUseCase {
    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * Crea un nuevo refresh token asociado a un usuario (se llama al hacer login).
     * Genera un UUID como token, lo hashea para almacenarlo de forma segura en BD,
     * y crea una nueva "familia" de tokens para esta sesión.
     */
    public Mono<RefreshTokenSession> createRefreshToken(String userId, long refreshExpireMs, long maxSessionMs) {
        String rawToken = UUID.randomUUID().toString();
        String tokenHash = hashToken(rawToken);
        String tokenFamily = UUID.randomUUID().toString();
        Instant now = Instant.now();

        RefreshToken refreshToken = RefreshToken.builder()
                .tokenHash(tokenHash)
                .userId(userId)
                .tokenFamily(tokenFamily)
                .expiresAt(now.plusMillis(refreshExpireMs))
                .absoluteSessionExpiry(now.plusMillis(maxSessionMs))
                .used(false)
                .revoked(false)
                .createdAt(now)
                .build();

        // Retorna el token opaco para el cliente junto con la metadata necesaria para asociar el access token.
        return refreshTokenRepository.save(refreshToken)
                .map(saved -> new RefreshTokenSession(rawToken, saved.getId(), saved.getUserId(), saved.getTokenFamily()));
    }

    /**
     * Rota un refresh token: valida el token actual, lo marca como usado,
     * y genera uno nuevo dentro de la misma familia.
     * Si el token ya fue usado (posible ataque), revoca toda la familia.
     */
    public Mono<RefreshTokenSession> rotateRefreshToken(String rawToken, long refreshExpireMs) {
        String tokenHash = hashToken(rawToken);

        return refreshTokenRepository.findByTokenHash(tokenHash)
                .switchIfEmpty(Mono.error(new InvalidRefreshTokenException("Refresh token no encontrado")))
                .flatMap(existingToken -> {
                    // Si el token ya fue usado, alguien puede estar reutilizándolo (posible robo).
                    // Revocamos TODA la familia de tokens para proteger al usuario
                    if (existingToken.isUsed() || existingToken.isRevoked()) {
                        return refreshTokenRepository.revokeAllByTokenFamily(existingToken.getTokenFamily())
                                .then(Mono.error(new InvalidRefreshTokenException(
                                        "Refresh token reutilizado - sesión revocada por seguridad")));
                    }

                    // Verificar si el token ya expiró
                    if (existingToken.getExpiresAt().isBefore(Instant.now())) {
                        return Mono.error(new InvalidRefreshTokenException("Refresh token expirado"));
                    }

                    // Verificar si la sesión absoluta ya venció (ej: más de 8h desde el login)
                    if (existingToken.getAbsoluteSessionExpiry().isBefore(Instant.now())) {
                        return Mono.error(new InvalidRefreshTokenException(
                                "Sesión expirada - debe iniciar sesión nuevamente"));
                    }

                    // Marcar el token actual como usado (ya no se puede reutilizar)
                    existingToken.setUsed(true);
                    return refreshTokenRepository.save(existingToken)
                            .flatMap(saved -> {
                                // Generar nuevo refresh token dentro de la misma familia
                                String newRawToken = UUID.randomUUID().toString();
                                String newTokenHash = hashToken(newRawToken);
                                Instant now = Instant.now();

                                RefreshToken newRefreshToken = RefreshToken.builder()
                                        .tokenHash(newTokenHash)
                                        .userId(existingToken.getUserId())
                                        // Misma familia: permite detectar reutilización del token anterior
                                        .tokenFamily(existingToken.getTokenFamily())
                                        .expiresAt(now.plusMillis(refreshExpireMs))
                                        // Se mantiene la expiración absoluta original de la sesión
                                        .absoluteSessionExpiry(existingToken.getAbsoluteSessionExpiry())
                                        .used(false)
                                        .revoked(false)
                                        .createdAt(now)
                                        .build();

                                return refreshTokenRepository.save(newRefreshToken)
                                        .map(savedNew -> new RefreshTokenSession(
                                                newRawToken,
                                                savedNew.getId(),
                                                savedNew.getUserId(),
                                                savedNew.getTokenFamily()));
                            });
                });
    }

    /**
     * Revoca todos los refresh tokens de un usuario (se llama al hacer logout)
     */
    public Mono<Void> revokeAllUserTokens(String userId) {
        // Se usa desde LogoutUseCase para revocar todos los refresh tokens al hacer logout
        return refreshTokenRepository.revokeAllByUserId(userId);
    }

    /**
     * Valida que el refresh token asociado al access token siga siendo el activo de la sesión.
     * Esto permite invalidar access tokens antiguos inmediatamente después de un refresh o logout.
     */
    public Mono<Boolean> isAccessSessionActive(String refreshTokenId) {
        Instant now = Instant.now();
        return refreshTokenRepository.findById(refreshTokenId)
                .map(refreshToken -> refreshToken.isActiveAt(now))
                .defaultIfEmpty(false);
    }

    /**
     * Genera un hash SHA-256 del token para almacenamiento seguro.
     * Nunca almacenamos el token en texto plano en la base de datos.
     */
    public static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al hashear token", e);
        }
    }
}

