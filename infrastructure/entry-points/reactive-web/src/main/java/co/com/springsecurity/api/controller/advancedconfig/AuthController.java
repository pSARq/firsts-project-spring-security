package co.com.springsecurity.api.controller.advancedconfig;

import co.com.springsecurity.api.config.security.jwt.JwtTokenProvider;
import co.com.springsecurity.dto.AuthRequestDTO;
import co.com.springsecurity.dto.AuthResponseDTO;
import co.com.springsecurity.dto.RefreshTokenRequestDTO;
import co.com.springsecurity.model.role.Permission;
import co.com.springsecurity.model.role.Role;
import co.com.springsecurity.usecase.logout.LogoutUseCase;
import co.com.springsecurity.usecase.refreshtoken.RefreshTokenUseCase;
import co.com.springsecurity.usecase.usersecurity.ValidateUserSecurityUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping(
        value = "/api/public/auth",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Avanzado - Autenticación (JWT)", description = "Login, refresh token y logout con JWT")
public class AuthController {

    private final ReactiveAuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final ValidateUserSecurityUseCase validateUserSecurityUseCase;

    /**
     * Endpoint de login: autentica al usuario y retorna un access token + refresh token.
     * El access token tiene vida corta (5-15 min) y se usa en cada request.
     * El refresh token tiene vida más larga (30 min) y sirve para obtener nuevos access tokens.
     */
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Login", description = "Autentica al usuario y retorna un accessToken (JWT) + refreshToken")
    public Mono<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
        return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()))
                .flatMap(authentication -> {
                    // Se vuelve a cargar el usuario de dominio para obtener su id interno.
                    return validateUserSecurityUseCase.execute(authentication.getName())
                            .flatMap(user -> refreshTokenUseCase.createRefreshToken(
                                            user.getId(),
                                            jwtTokenProvider.getRefreshExpireMs(),
                                            jwtTokenProvider.getMaxSessionMs())
                                    .map(session -> AuthResponseDTO.builder()
                                            .accessToken(jwtTokenProvider.generateToken(
                                                    authentication,
                                                    user.getId(),
                                                    session.refreshTokenId()))
                                            .refreshToken(session.rawToken())
                                            .expiresIn(jwtTokenProvider.getAccessTokenExpirationSeconds())
                                            .build()));
                });
    }

    /**
     * Endpoint de refresh: rota el refresh token y emite nuevos tokens.
     * El refresh token anterior queda invalidado (one-time use).
     * Si se detecta reutilización de un token ya consumido, se revoca toda la sesión.
     */
    @PostMapping(value = "/refresh", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Refresh token", description = "Rota el refresh token y emite nuevos tokens. El refresh token anterior queda invalidado.")
    public Mono<AuthResponseDTO> refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
        return refreshTokenUseCase.rotateRefreshToken(request.getRefreshToken(), jwtTokenProvider.getRefreshExpireMs())
                .flatMap(session -> {
                    // Cargar el usuario por id para generar el nuevo access token.
                    return validateUserSecurityUseCase.executeById(session.userId())
                            .map(user -> {
                                // Extraer nombres de roles y permisos para incluir en el JWT
                                List<String> roles = user.getRoles().stream()
                                        .map(Role::getName)
                                        .toList();
                                List<String> permissions = user.getRoles().stream()
                                        .flatMap(role -> role.getPermissions().stream())
                                        .map(Permission::getName)
                                        .distinct()
                                        .toList();

                                String newAccessToken = jwtTokenProvider.generateTokenFromUsername(
                                        user.getId(), user.getUsername(), roles, permissions, session.refreshTokenId());
                                return AuthResponseDTO.builder()
                                        .accessToken(newAccessToken)
                                        .refreshToken(session.rawToken()) // Nuevo refresh token rotado
                                        .expiresIn(jwtTokenProvider.getAccessTokenExpirationSeconds())
                                        .build();
                            });
                });
    }

    /**
     * Endpoint de logout: revoca el access token actual (blacklist) y todos los refresh tokens del usuario.
     * Después del logout, tanto el access token como los refresh tokens quedan inutilizables.
     * El endpoint es público para permitir logout incluso si hay problemas de autenticación,
     * pero requiere el Bearer token en el header para identificar qué token revocar.
     */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Logout", description = "Revoca el access token (blacklist) y todos los refresh tokens del usuario. Requiere Bearer token en el header. NO FUNCIONA DESDE EL SWAGGER, toca ejecutarlo desde postman")
    public Mono<Void> logout(ServerWebExchange exchange) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Mono.empty();
        }

        String token = authHeader.substring(7);
        String jti = jwtTokenProvider.extractJti(token);
        String userId = jwtTokenProvider.extractUserId(token);
        Instant expiry = jwtTokenProvider.extractExpiration(token);

        if (userId == null || userId.isBlank()) {
            String username = jwtTokenProvider.extractUsername(token);
            return validateUserSecurityUseCase.execute(username)
                    .flatMap(user -> logoutUseCase.execute(jti, expiry, user.getId()));
        }

        // Blacklistear el access token y revocar todos los refresh tokens del usuario
        return logoutUseCase.execute(jti, expiry, userId);
    }
}