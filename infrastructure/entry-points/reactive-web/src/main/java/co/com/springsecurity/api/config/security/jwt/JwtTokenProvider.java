package co.com.springsecurity.api.config.security.jwt;

import co.com.springsecurity.api.config.security.model.DataTokenJwt;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Proveedor de tokens JWT que maneja la generación y validación de tokens.
 * Cada token generado incluye un JTI (JWT ID) único que permite blacklistearlo
 * individualmente al hacer logout sin invalidar otros tokens.
 */
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {
    @Value("${security.jwt.token.expire-length:300000}") // 5 minutos por defecto
    private long validityInMilliseconds;

    @Value("${security.jwt.token.refresh-expire-length:1800000}") // 30 minutos por defecto
    private long refreshValidityInMilliseconds;

    @Value("${security.jwt.token.max-session-length:28800000}") // 8 horas por defecto
    private long maxSessionLengthInMilliseconds;

    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final ObjectMapper objectMapper;

    private static final String ROLE_PREFIX = "ROLE_";
    private static final String ROLES_CLAIM = "roles";
    private static final String AUTHORITIES_CLAIM = "authorities";
    private static final String DATA_CLAIM = "data";
    private static final String USER_ID_CLAIM = "uid";
    private static final String REFRESH_TOKEN_ID_CLAIM = "rtid";

    /**
     * Genera un access token JWT a partir de la autenticación del usuario.
     * Incluye roles, permisos y un JTI único para poder blacklistearlo en logout.
     */
    public String generateToken(Authentication authentication, String userId, String refreshTokenId) {
        // Verificamos que el principal sea UserDetails (lo será siempre si se usa nuestro ReactiveUserDetailsService).
        // Si no lo es, lanzamos excepción explícita.
        if (!(authentication.getPrincipal() instanceof UserDetails user)) {
            throw new IllegalArgumentException("El principal de la autenticación debe ser una instancia de UserDetails");
        }

        List<String> authorities = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // Separar roles (con prefijo ROLE_) y permisos (sin prefijo) para almacenarlos
        // en claims separados dentro del JWT
        List<String> roles = authorities.stream()
                .filter(a -> a.startsWith(ROLE_PREFIX))
                .map(a -> a.substring(5))
                .toList();

        List<String> permissions = authorities.stream()
                .filter(a -> !a.startsWith(ROLE_PREFIX))
                .toList();

        Claims claims = Jwts.claims()
                .subject(user.getUsername())
                .add(ROLES_CLAIM, roles)
                .add(AUTHORITIES_CLAIM, permissions)
                .build();

        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);

        return Jwts.builder()
                .subject(authentication.getName())
                .claim(DATA_CLAIM, claims)
                .claim(USER_ID_CLAIM, userId)
                .claim(REFRESH_TOKEN_ID_CLAIM, refreshTokenId)
                // JTI (JWT ID) único para cada token - permite blacklistearlo individualmente al hacer logout
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(validity)
                // Se firma con la clave privada usando RS256 (RSA + SHA-256)
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    /**
     * Genera un access token a partir de un username (usado en el flujo de refresh token
     * cuando no tenemos el objeto Authentication completo)
     */
    public String generateTokenFromUsername(String userId, String username, List<String> roles, List<String> permissions,
                                            String refreshTokenId) {
        Claims claims = Jwts.claims()
                .subject(username)
                .add(ROLES_CLAIM, roles)
                .add(AUTHORITIES_CLAIM, permissions)
                .build();

        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);

        return Jwts.builder()
                .subject(username)
                .claim(DATA_CLAIM, claims)
                .claim(USER_ID_CLAIM, userId)
                .claim(REFRESH_TOKEN_ID_CLAIM, refreshTokenId)
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(validity)
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    public Authentication getAuthentication(String token) {
        Claims claims = extractClaims(token);

        DataTokenJwt data = objectMapper.convertValue(claims.get(DATA_CLAIM), DataTokenJwt.class);
        List<String> roles = data.roles();
        List<String> permissions = data.authorities();

        // Convertimos roles y permisos a GrantedAuthority
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        roles.forEach(role -> authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + role)));
        permissions.forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));

        return new UsernamePasswordAuthenticationToken(claims.getSubject(), "", authorities);
    }

    /**
     * Extrae el JTI (JWT ID) del token. Se usa para verificar si el token está en la blacklist.
     */
    public String extractJti(String token) {
        return extractClaims(token).getId();
    }

    /**
     * Extrae el username (subject) del token.
     */
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public String extractUserId(String token) {
        return extractClaims(token).get(USER_ID_CLAIM, String.class);
    }

    public String extractRefreshTokenId(String token) {
        return extractClaims(token).get(REFRESH_TOKEN_ID_CLAIM, String.class);
    }

    /**
     * Extrae la fecha de expiración del token como Instant.
     * Se usa al hacer logout para saber hasta cuándo mantener el token en la blacklist.
     */
    public Instant extractExpiration(String token) {
        return extractClaims(token).getExpiration().toInstant();
    }

    /**
     * Retorna la duración del access token en segundos (para informar al cliente en la respuesta)
     */
    public long getAccessTokenExpirationSeconds() {
        return validityInMilliseconds / 1000;
    }

    /**
     * Retorna la duración del refresh token en milisegundos
     */
    public long getRefreshExpireMs() {
        return refreshValidityInMilliseconds;
    }

    /**
     * Retorna la duración máxima de sesión en milisegundos
     */
    public long getMaxSessionMs() {
        return maxSessionLengthInMilliseconds;
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}