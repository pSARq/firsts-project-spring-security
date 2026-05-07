package co.com.springsecurity.records;

/**
 * Metadata de sesión que se devuelve al crear o rotar refresh tokens.
 * Se mantiene fuera del use case para no acoplar contratos de dominio a una clase interna.
 */
public record RefreshTokenSession(String rawToken, String refreshTokenId, String userId, String tokenFamily) {
}

