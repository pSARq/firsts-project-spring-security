package co.com.springsecurity.exception;

// Excepción que se lanza cuando un token de acceso ha sido revocado (logout) y aún no ha expirado
public class TokenRevokedException extends RuntimeException {
    public TokenRevokedException(String message) {
        super(message);
    }
}

