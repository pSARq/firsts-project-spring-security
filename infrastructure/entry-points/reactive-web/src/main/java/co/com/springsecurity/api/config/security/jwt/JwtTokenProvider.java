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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

//Aqui se define el proveedor de tokens JWT, que maneja la generación y validación de tokens JWT
//@Getter
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {
    @Value("${security.jwt.token.expire-length:3600000}") // 1 hora por defecto
    private long validityInMilliseconds;

    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final ObjectMapper objectMapper;

    private static final String ROLE_PREFIX = "ROLE_";
    private static final String ROLES_CLAIM = "roles";
    private static final String AUTHORITIES_CLAIM = "authorities";
    private static final String DATA_CLAIM = "data";

    public String generateToken(Authentication authentication) {
        if (authentication.getPrincipal() instanceof UserDetails user) {
            List<String> authorities = user.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            // Separar roles y permisos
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
                    .issuedAt(now)
                    .expiration(validity)
                    // Se firma con la clave privada usando RS256 (RSA + SHA-256)
                    .signWith(privateKey, Jwts.SIG.RS256)
                    .compact();
        }
        return null; // Si el principal no es un UserDetails, no se genera el token
    }

    public Authentication getAuthentication(String token) {
        Claims claims = extractClaims(token);

        DataTokenJwt data = objectMapper.convertValue(claims.get(DATA_CLAIM), DataTokenJwt.class);
        List<String> roles = data.roles();
        List<String> permissions = data.authorities();

        // Convertimos roles y permisos a GrantedAuthority
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        roles.forEach(role -> authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + role))); // Se agrega prefijo "ROLE_"
        permissions.forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));

        return new UsernamePasswordAuthenticationToken(claims.getSubject(), "", authorities);
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}