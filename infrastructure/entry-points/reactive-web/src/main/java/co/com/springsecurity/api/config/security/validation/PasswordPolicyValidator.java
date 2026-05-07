package co.com.springsecurity.api.config.security.validation;

import co.com.springsecurity.exception.WeakPasswordException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Validador de contraseñas basado en la política definida en application.yaml (password.policy.*).
 * Verifica que la contraseña cumpla con todos los requisitos de seguridad antes de permitir
 * la creación de un usuario. Esto es fundamental en un sistema bancario donde las contraseñas
 * débiles son un vector de ataque común.
 */
@Component
public class PasswordPolicyValidator {

    // Longitud mínima de la contraseña (por defecto 12 caracteres - estándar bancario)
    @Value("${password.policy.min-length:12}")
    private int minLength;

    // Requiere al menos un dígito numérico (0-9)
    @Value("${password.policy.require-digits:true}")
    private boolean requireDigits;

    // Requiere al menos una letra mayúscula (A-Z)
    @Value("${password.policy.require-uppercase:true}")
    private boolean requireUppercase;

    // Requiere al menos una letra minúscula (a-z)
    @Value("${password.policy.require-lowercase:true}")
    private boolean requireLowercase;

    // Requiere al menos un carácter especial (!@#$%^&* etc.)
    @Value("${password.policy.require-special-chars:true}")
    private boolean requireSpecialChars;

    // Máximo de caracteres repetitivos consecutivos permitidos (ej: "aaa" con max=2 sería inválido)
    @Value("${password.policy.max-repetitive-chars:2}")
    private int maxRepetitiveChars;

    /**
     * Valida que la contraseña cumpla con TODAS las reglas de la política.
     * Si alguna regla falla, lanza WeakPasswordException con el detalle de las violaciones.
     *
     * @param password La contraseña en texto plano a validar (antes de encriptar)
     * @throws WeakPasswordException si la contraseña no cumple con la política
     */
    public void validate(String password) {
        List<String> violations = new ArrayList<>();

        // Validar longitud mínima
        if (password == null || password.length() < minLength) {
            violations.add("La contraseña debe tener al menos " + minLength + " caracteres");
        }

        if (password != null) {
            // Validar que contenga al menos un dígito
            if (requireDigits && !password.matches(".*\\d.*")) {
                violations.add("La contraseña debe contener al menos un dígito");
            }

            // Validar que contenga al menos una mayúscula
            if (requireUppercase && !password.matches(".*[A-Z].*")) {
                violations.add("La contraseña debe contener al menos una letra mayúscula");
            }

            // Validar que contenga al menos una minúscula
            if (requireLowercase && !password.matches(".*[a-z].*")) {
                violations.add("La contraseña debe contener al menos una letra minúscula");
            }

            // Validar que contenga al menos un carácter especial
            if (requireSpecialChars && !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
                violations.add("La contraseña debe contener al menos un carácter especial");
            }

            // Validar que no tenga caracteres repetitivos consecutivos que excedan el máximo
            // Ejemplo: con max=2, "aa" es válido pero "aaa" no
            if (hasExcessiveRepetitiveChars(password)) {
                violations.add("La contraseña no puede tener más de " + maxRepetitiveChars + " caracteres repetitivos consecutivos");
            }
        }

        // Si hay violaciones, lanzar excepción con todas las reglas que falló
        if (!violations.isEmpty()) {
            throw new WeakPasswordException(String.join("; ", violations));
        }
    }

    /**
     * Verifica si la contraseña tiene más caracteres repetitivos consecutivos de los permitidos.
     * Ejemplo: con maxRepetitiveChars=2, "aab" es OK, "aaab" no lo es.
     */
    private boolean hasExcessiveRepetitiveChars(String password) {
        int count = 1;
        for (int i = 1; i < password.length(); i++) {
            if (password.charAt(i) == password.charAt(i - 1)) {
                count++;
                if (count > maxRepetitiveChars) {
                    return true;
                }
            } else {
                count = 1;
            }
        }
        return false;
    }
}

