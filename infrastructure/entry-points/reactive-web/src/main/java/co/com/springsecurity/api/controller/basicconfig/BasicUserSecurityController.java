package co.com.springsecurity.api.controller.basicconfig;

import co.com.springsecurity.api.config.security.validation.PasswordPolicyValidator;
import co.com.springsecurity.dto.UserSecurityDTO;
import co.com.springsecurity.model.role.Role;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.usecase.usersecurity.SaveUserSecurityUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Controlador para crear usuarios usando la configuración BÁSICA (HTTP Basic).
 * Este es el equivalente "simple" de UserSecurityController (avanzado).
 * La diferencia es que aquí se requiere autenticación HTTP Basic en vez de JWT.
 * Ambos escriben en la misma base de datos, por lo que los usuarios creados aquí
 * también funcionan con la configuración avanzada y viceversa.
 */
@RestController
@RequestMapping(
        path = "/api/basic/private/user-security",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Básico - Gestión de Usuarios (HTTP Basic)", description = "CRUD de usuarios protegido con HTTP Basic auth")
@SecurityRequirement(name = "basicAuth") // Indica a Swagger que este endpoint requiere autenticación básica
public class BasicUserSecurityController {
    private final SaveUserSecurityUseCase saveUserSecurityUseCase;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyValidator passwordPolicyValidator;

    @PostMapping(path = "/create")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear usuario (HTTP Basic)", description = "Crea un usuario nuevo. Requiere autenticación HTTP Basic con rol SUPER_ADMIN.")
    public Mono<UserSecurityDTO> createUserSecurity(@Valid @RequestBody UserSecurityDTO userSecurityDTO) {
        //TODO: Toda esta logica se deja en el controlador por simplicidad del ejemplo, pero en un proyecto real deberia estar en el use case.

        // Validar que la contraseña cumpla con la política de seguridad antes de encriptarla
        passwordPolicyValidator.validate(userSecurityDTO.getPassword());

        // Convertir los IDs de roles en objetos Role
        List<Role> roles = userSecurityDTO.getRoleIds().stream()
                .map(roleId -> Role.builder().id(roleId).build())
                .toList();

        // Construir el objeto UserSecurity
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
}
