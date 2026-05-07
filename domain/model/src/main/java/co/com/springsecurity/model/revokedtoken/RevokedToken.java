package co.com.springsecurity.model.revokedtoken;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Modelo de dominio que representa un access token revocado (blacklisted).
 * Cuando un usuario hace logout, su access token vigente se agrega a esta lista
 * para que sea rechazado en el filtro JWT hasta que expire naturalmente.
 * Esto permite invalidación inmediata del access token sin esperar a que expire.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class RevokedToken {
    private String id;
    // JTI (JWT ID) del access token revocado - identificador único del token
    private String jti;
    // Fecha de expiración original del token. Se almacena para poder limpiar tokens expirados
    // de la tabla periódicamente y evitar que crezca indefinidamente
    private Instant expiresAt;
    // Fecha en que se revocó el token
    private Instant revokedAt;
}

