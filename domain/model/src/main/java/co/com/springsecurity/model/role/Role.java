package co.com.springsecurity.model.role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Modelo de dominio que representa un rol del sistema.
 * Cada rol puede tener múltiples permisos asociados.
 * Ejemplo: ADMIN tiene permisos CREATE_USER, DELETE_USER, etc.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Role {
    private String id;
    // Nombre único del rol, ej: ADMIN, USER, SUPER_ADMIN
    private String name;
    // Descripción del rol para documentación/auditoría
    private String description;
    // Lista de permisos asociados al rol
    private List<Permission> permissions;
}

