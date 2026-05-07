package co.com.springsecurity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la solicitud de refresh token.
 * El cliente envía el refresh token recibido previamente para obtener nuevos tokens.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequestDTO {
    @NotBlank(message = "El refresh token es requerido")
    private String refreshToken;
}

