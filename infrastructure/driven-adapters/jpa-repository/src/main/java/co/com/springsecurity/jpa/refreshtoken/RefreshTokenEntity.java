package co.com.springsecurity.jpa.refreshtoken;

import co.com.springsecurity.jpa.usersecurity.UserSecurityEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Entidad JPA que representa un refresh token en la tabla "refresh_tokens".
 * Se usa para implementar la rotación de tokens y detección de reutilización.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "refresh_tokens", indexes = {
        // Índice para buscar rápidamente por hash (validación al refrescar)
        @Index(name = "idx_refresh_token_hash", columnList = "token_hash"),
        // Índice para revocar por familia (detección de reutilización)
        @Index(name = "idx_refresh_token_family", columnList = "token_family"),
        // Índice para revocar por usuario (logout)
        @Index(name = "idx_refresh_token_user_id", columnList = "user_id")
})
public class RefreshTokenEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // Hash SHA-256 del token (nunca se almacena en texto plano)
    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    // Usuario al que pertenece este refresh token (relación real por FK)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserSecurityEntity user;

    // Familia del token: todos los tokens de una misma sesión comparten familia
    @Column(name = "token_family", nullable = false)
    private String tokenFamily;

    // Fecha de expiración del refresh token
    @Column(nullable = false)
    private Instant expiresAt;

    // Expiración absoluta de la sesión (ej: 8h desde el login)
    @Column(nullable = false)
    private Instant absoluteSessionExpiry;

    // true si el token ya fue consumido para rotación
    @Column(nullable = false)
    private boolean used;

    // true si el token fue revocado (logout, detección de reutilización)
    @Column(nullable = false)
    private boolean revoked;

    // Fecha de creación del token
    @Column(nullable = false)
    private Instant createdAt;
}

