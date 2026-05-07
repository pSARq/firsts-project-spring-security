package co.com.springsecurity.exception;

// Excepción que se lanza cuando un refresh token ya fue usado o no existe (posible ataque de reutilización)
public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}
