package co.com.springsecurity.jpa.usersecurity;

import co.com.springsecurity.jpa.userroles.UserRolesEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Entidad JPA que representa la tabla de usuarios del sistema.
 * Tiene una relación muchos a muchos con roles a través de la tabla intermedia "user_roles".
 * Los permisos se obtienen indirectamente a través de los roles asignados.
 */
@Data
@EqualsAndHashCode(exclude = "userRoles")
@ToString(exclude = "userRoles")
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "user_security")
public class UserSecurityEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    // Relación uno a muchos con la tabla intermedia "user_roles".
    // Se usa CascadeType.ALL para que al guardar el usuario se guarden sus roles.
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<UserRolesEntity> userRoles;
}
