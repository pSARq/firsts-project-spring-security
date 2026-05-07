package co.com.springsecurity.jpa.rolepermissions;

import co.com.springsecurity.jpa.role.PermissionEntity;
import co.com.springsecurity.jpa.role.RoleEntity;
import jakarta.persistence.*;
import lombok.*;

@Data
@EqualsAndHashCode(exclude = {"role", "permission"})
@ToString(exclude = {"role", "permission"})
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(
        name = "role_permissions",
        uniqueConstraints = {
                @UniqueConstraint(name = "role_permission_unique_constraint", columnNames = {"role_id", "permission_id"})
        }
)
public class RolePermissionsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleEntity role;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "permission_id", nullable = false)
    private PermissionEntity permission;
}
