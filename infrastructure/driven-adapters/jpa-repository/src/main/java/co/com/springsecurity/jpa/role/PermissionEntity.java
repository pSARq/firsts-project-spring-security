package co.com.springsecurity.jpa.role;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad JPA que representa la tabla de permisos.
 * Los permisos son acciones granulares que se asignan a roles, no directamente a usuarios.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "permissions")
public class PermissionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // Nombre único del permiso, ej: CREATE_USER, VIEW_ACCOUNTS, MAKE_TRANSFER
    @Column(nullable = false, unique = true)
    private String name;

    // Descripción legible del permiso para auditoría
    @Column
    private String description;
}

