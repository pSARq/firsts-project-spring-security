package co.com.springsecurity.api.controller.advancedconfig;

import co.com.springsecurity.api.config.security.validation.PasswordPolicyValidator;
import co.com.springsecurity.dto.UserSecurityDTO;
import co.com.springsecurity.model.role.Role;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.usecase.usersecurity.SaveUserSecurityUseCase;
import co.com.springsecurity.usecase.usersecurity.ValidateUserSecurityUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Controlador de gestión de usuarios con seguridad avanzada (JWT).
 *
 * Cada endpoint demuestra una forma diferente de proteger con @PreAuthorize:
 *
 * 1. ROL + PERMISO: hasRole('X') and hasAuthority('Y') → El usuario debe tener AMBOS.
 *    Uso real: operaciones críticas donde se quiere doble verificación.
 *
 * 2. SOLO ROL: hasRole('X') → Cualquier usuario con ese rol, sin importar permisos.
 *    Uso real: endpoints generales de un módulo (ej: todo /admin/** requiere rol ADMIN).
 *
 * 3. SOLO PERMISO: hasAuthority('Y') → Cualquier usuario que tenga el permiso, sin importar su rol.
 *    Uso real: la forma MÁS RECOMENDADA en proyectos reales. Los permisos se gestionan desde BD,
 *    así que se pueden cambiar sin tocar código. Si mañana el rol ADMIN ya no puede borrar usuarios,
 *    solo se quita el permiso DELETE_USER del rol ADMIN en la tabla role_permissions.
 *
 * Nota: hasRole('X') internamente busca "ROLE_X" en las authorities.
 *       hasAuthority('Y') busca "Y" exacto en las authorities.
 *       Por eso en SharedSecurityConfig los roles se agregan con prefijo "ROLE_" y los permisos sin prefijo.
 */
@RestController
@RequestMapping(
        value = "/api/private/user-security",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Avanzado - Gestión de Usuarios (JWT)", description = "CRUD de usuarios protegido con JWT. Cada endpoint muestra una forma distinta de aplicar autorización.")
@SecurityRequirement(name = "bearerAuth") // Indica a Swagger que estos endpoints requieren Bearer token JWT
public class UserSecurityController {
    private final SaveUserSecurityUseCase saveUserSecurityUseCase;
    private final ValidateUserSecurityUseCase validateUserSecurityUseCase;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyValidator passwordPolicyValidator;

    // =====================================================================
    // EJEMPLO 1: Proteger por ROL + PERMISO (ambos requeridos)
    // Solo puede ejecutarlo quien tenga el rol SUPER_ADMIN Y además tenga el permiso CREATE_USER.
    // En este caso es redundante porque SUPER_ADMIN ya tiene CREATE_USER, pero sirve como ejemplo
    // de cómo combinar ambas validaciones para operaciones críticas.
    // =====================================================================
    @PostMapping(path = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN') and hasAuthority('CREATE_USER')")
    @Operation(
            summary = "Crear usuario (Rol + Permiso)",
            description = "Requiere ROL 'SUPER_ADMIN' Y PERMISO 'CREATE_USER'. " +
                    "Ejemplo de protección combinada para operaciones críticas."
    )
    public Mono<UserSecurityDTO> createUserSecurity(@Valid @RequestBody UserSecurityDTO userSecurityDTO) {
        //TODO: Toda esta logica se deja en el controlador por simplicidad del ejemplo, pero en un proyecto real deberia estar en el use case.

        // Validar que la contraseña cumpla con la política de seguridad antes de encriptarla
        passwordPolicyValidator.validate(userSecurityDTO.getPassword());

        // Convertir los nombres de roles (strings) a objetos Role del dominio
        List<Role> roles = userSecurityDTO.getRoleIds().stream()
                .map(roleName -> Role.builder().id(roleName).build())
                .toList();

        UserSecurity userSecurity = UserSecurity.builder()
                .username(userSecurityDTO.getUsername())
                .password(passwordEncoder.encode(userSecurityDTO.getPassword()))
                .roles(roles)
                .build();

        return saveUserSecurityUseCase.execute(userSecurity)
                .map(saved -> UserSecurityDTO.builder()
                        .id(saved.getId())
                        .username(saved.getUsername())
                        // El password no se incluye gracias a @JsonProperty(WRITE_ONLY) en el DTO
                        .roleIds(saved.getRoles().stream().map(Role::getName).toList())
                        .build());
    }

    // =====================================================================
    // EJEMPLO 2: Proteger SOLO por ROL
    // Cualquier usuario con rol ADMIN puede ver usuarios, sin importar sus permisos específicos.
    // Se usa cuando se quiere dar acceso amplio a un módulo completo por rol.
    // Roles que tienen acceso: ADMIN, SUPER_ADMIN (porque ambos incluyen funciones de admin)
    //
    // Nota: hasAnyRole('ADMIN', 'SUPER_ADMIN') permite CUALQUIERA de los dos roles.
    //       hasRole('ADMIN') solo permite ese rol específico.
    // =====================================================================
    @GetMapping(path = "/find")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(
            summary = "Buscar usuario por username (Solo Rol)",
            description = "Requiere ROL 'ADMIN' o 'SUPER_ADMIN'. " +
                    "Ejemplo de protección solo por rol para dar acceso amplio a un módulo."
    )
    public Mono<UserSecurityDTO> findByUsername(@RequestParam("username") String username) {
        return validateUserSecurityUseCase.execute(username)
                .map(user -> UserSecurityDTO.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        // No se retorna el password por seguridad
                        .roleIds(user.getRoles().stream().map(Role::getName).toList())
                        .build());
    }

    // =====================================================================
    // EJEMPLO 3: Proteger SOLO por PERMISO (la forma MÁS RECOMENDADA en proyectos reales)
    // Cualquier usuario que tenga el permiso VIEW_USERS puede acceder, sin importar su rol.
    // Esto permite que los permisos se gestionen desde la BD sin tocar código:
    //   - Si mañana se crea un rol "AUDITOR" y se le asigna VIEW_USERS en la tabla role_permissions,
    //     automáticamente puede acceder a este endpoint sin cambiar una sola línea de código.
    //   - Si se le quita VIEW_USERS al rol ADMIN, automáticamente pierde acceso.
    //
    // Roles que actualmente tienen acceso (según data-dev.sql):
    //   - ADMIN (tiene VIEW_USERS)
    //   - SUPER_ADMIN (tiene VIEW_USERS)
    //   - USER NO tiene acceso (no tiene VIEW_USERS)
    // =====================================================================
    @GetMapping(path = "/exists")
    @PreAuthorize("hasAuthority('VIEW_USERS')")
    @Operation(
            summary = "Verificar si un usuario existe (Solo Permiso) ⭐ RECOMENDADO",
            description = "Requiere PERMISO 'VIEW_USERS' (sin importar el rol). " +
                    "Forma recomendada en proyectos reales: los permisos se gestionan desde BD sin tocar código."
    )
    public Mono<Boolean> existsByUsername(@RequestParam("username") String username) {
        // Retorna true si el usuario existe, error 404 si no
        return validateUserSecurityUseCase.execute(username)
                .map(user -> true);
    }
}
