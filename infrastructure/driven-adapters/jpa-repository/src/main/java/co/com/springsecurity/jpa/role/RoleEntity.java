package co.com.springsecurity.jpa.role;

import co.com.springsecurity.jpa.rolepermissions.RolePermissionsEntity;
import co.com.springsecurity.jpa.userroles.UserRolesEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Entidad JPA que representa la tabla de roles.
 * Un rol tiene una relación muchos a muchos con permisos a través de la tabla intermedia role_permissions.
 * Esto permite asignar múltiples permisos a un rol sin duplicar datos.
 */
@Data
@EqualsAndHashCode(exclude = {"userRoles", "rolePermissions"})
@ToString(exclude = {"userRoles", "rolePermissions"})
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "roles")
public class RoleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    // Nombre único del rol, ej: ADMIN, USER, SUPER_ADMIN
    @Column(nullable = false, unique = true)
    private String name;

    // Descripción legible del rol para auditoría
    @Column
    private String description;

    // Relación uno a muchos con la tabla intermedia "role_permissions".
    // EAGER porque al cargar un rol siempre necesitamos sus permisos para la autorización.
    // CascadeType.ALL permite guardar/eliminar permisos en cascada desde el rol.
    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<RolePermissionsEntity> rolePermissions;

    @OneToMany(mappedBy = "role")
    private List<UserRolesEntity> userRoles;
}


