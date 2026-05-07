package co.com.springsecurity.model.role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo de dominio que representa un permiso granular del sistema.
 * Los permisos se asignan a roles, no directamente a usuarios.
 * Ejemplo: CREATE_USER, VIEW_ACCOUNTS, MAKE_TRANSFER
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Permission {
    private String id;
    // Nombre único del permiso, ej: CREATE_USER, VIEW_ACCOUNTS
    private String name;
    // Descripción del permiso para documentación/auditoría
    private String description;
}

