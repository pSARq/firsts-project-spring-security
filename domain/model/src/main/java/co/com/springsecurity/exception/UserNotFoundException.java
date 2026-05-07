package co.com.springsecurity.exception;

// Excepción que se lanza cuando un usuario no existe en la base de datos
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}

