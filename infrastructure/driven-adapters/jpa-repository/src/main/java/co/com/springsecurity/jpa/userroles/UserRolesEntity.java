package co.com.springsecurity.jpa.userroles;

import co.com.springsecurity.jpa.role.RoleEntity;
import co.com.springsecurity.jpa.usersecurity.UserSecurityEntity;
import jakarta.persistence.*;
import lombok.*;

@Data
@EqualsAndHashCode(exclude = {"user", "role"})
@ToString(exclude = {"user", "role"})
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(
        name = "user_roles",
        uniqueConstraints = {
                @UniqueConstraint(name = "user_role_unique_constraint", columnNames = {"user_id", "role_id"})
        }
)
public class UserRolesEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserSecurityEntity user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private RoleEntity role;
}
