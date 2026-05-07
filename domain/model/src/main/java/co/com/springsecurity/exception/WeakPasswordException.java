package co.com.springsecurity.exception;

// Excepción que se lanza cuando la contraseña no cumple con la política de seguridad definida en la configuración
public class WeakPasswordException extends RuntimeException {
    public WeakPasswordException(String message) {
        super(message);
    }
}

