package co.com.springsecurity.model.usersecurity;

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
    private List<String> roles;
    private List<String> authorities; // Son los permisos asociados al rol del usuario
}
