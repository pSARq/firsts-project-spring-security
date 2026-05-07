package co.com.springsecurity.jpa.revokedtoken;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Entidad JPA que representa un access token revocado (blacklist) en la tabla "revoked_tokens".
 * Cuando un usuario hace logout, el access token activo se agrega aquí para ser rechazado
 * en el filtro JWT hasta que expire naturalmente.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "revoked_tokens", indexes = {
        // Índice para buscar rápidamente por JTI (se consulta en cada request protegida)
        @Index(name = "idx_revoked_token_jti", columnList = "jti")
})
public class RevokedTokenEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // JTI (JWT ID) único del access token revocado
    @Column(nullable = false, unique = true)
    private String jti;

    // Fecha de expiración original del token (para limpiar registros viejos periódicamente)
    @Column(nullable = false)
    private Instant expiresAt;

    // Fecha en que se revocó el token
    @Column(nullable = false)
    private Instant revokedAt;
}

