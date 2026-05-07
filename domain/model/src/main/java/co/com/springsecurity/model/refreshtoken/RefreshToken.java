package co.com.springsecurity.model.refreshtoken;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Modelo de dominio que representa un refresh token persistido en base de datos.
 * Cada refresh token pertenece a una "familia" (tokenFamily) que agrupa todos los tokens
 * generados a partir de un mismo login. Si se detecta reutilización de un token ya usado,
 * se invalida toda la familia para proteger contra ataques de robo de token.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class RefreshToken {
    private String id;
    // Hash del refresh token (nunca almacenamos el token en texto plano)
    private String tokenHash;
    // Identificador interno del usuario al que pertenece este refresh token
    private String userId;
    // Familia del token: agrupa todos los refresh tokens generados desde un mismo login.
    // Si se reutiliza un token ya consumido, se revoca toda la familia (reuse detection)
    private String tokenFamily;
    // Fecha de expiración del refresh token
    private Instant expiresAt;
    // Fecha máxima absoluta de la sesión (ej: 8h desde el login). Después de esta fecha
    // no se permite más rotación y el usuario debe re-autenticarse
    private Instant absoluteSessionExpiry;
    // Indica si el token ya fue usado para obtener uno nuevo (rotación). Un token usado no puede reutilizarse
    private boolean used;
    // Indica si el token fue revocado (por logout, detección de reutilización, etc.)
    private boolean revoked;
    // Fecha de creación del token
    private Instant createdAt;

    public boolean isActiveAt(Instant instant) {
        return !used
                && !revoked
                && expiresAt != null
                && absoluteSessionExpiry != null
                && expiresAt.isAfter(instant)
                && absoluteSessionExpiry.isAfter(instant);
    }
}
