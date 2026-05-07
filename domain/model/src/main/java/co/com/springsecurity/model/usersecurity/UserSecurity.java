package co.com.springsecurity.model.usersecurity;

import co.com.springsecurity.model.role.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class UserSecurity {
    private String id;
    private String username;
    private String password;
    // Relación muchos a muchos con roles. Cada rol contiene sus permisos asociados.
    // Se modela como lista de objetos Role en vez de strings para reflejar el esquema relacional real
    private List<Role> roles;
}
