package co.com.springsecurity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de respuesta de autenticación.
 * Incluye el access token (JWT de corta vida) y el refresh token (para obtener nuevos access tokens sin re-login).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponseDTO {
    // JWT de acceso con duración corta (ej: 5-15 min). Se envía en cada request protegida como Bearer token
    private String accessToken;
    // Token opaco de larga vida para obtener nuevos access tokens sin re-autenticarse.
    // Solo se usa una vez (rotación). Al usarlo se recibe uno nuevo
    private String refreshToken;
    // Tiempo de expiración del access token en segundos (para que el cliente sepa cuándo refrescar)
    private long expiresIn;
}