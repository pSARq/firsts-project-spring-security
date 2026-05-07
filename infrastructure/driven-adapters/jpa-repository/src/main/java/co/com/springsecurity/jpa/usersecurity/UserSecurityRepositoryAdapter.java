package co.com.springsecurity.jpa.usersecurity;

import co.com.springsecurity.jpa.role.PermissionEntity;
import co.com.springsecurity.jpa.role.RoleEntity;
import co.com.springsecurity.jpa.role.RoleJPARepository;
import co.com.springsecurity.jpa.rolepermissions.RolePermissionsEntity;
import co.com.springsecurity.jpa.userroles.UserRolesEntity;
import co.com.springsecurity.model.role.Permission;
import co.com.springsecurity.model.role.Role;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.model.usersecurity.gateways.UserSecurityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;
import java.util.List;

/**
 * Adaptador JPA que implementa el gateway UserSecurityRepository del dominio.
 * Convierte entre las entidades JPA (con relaciones a través de UserRoles) y los modelos de dominio.
 */
@Service
@RequiredArgsConstructor
public class UserSecurityRepositoryAdapter implements UserSecurityRepository {
    private final UserSecurityJPARepository userRepository;
    private final RoleJPARepository roleRepository;

    @Override
    public Mono<UserSecurity> findById(String id) {
        return Mono.fromCallable(() -> userRepository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optionalEntity -> Mono.justOrEmpty(optionalEntity.map(this::toDomain)));
    }

    @Override
    public Mono<UserSecurity> findByUsername(String username) {
        return Mono.fromCallable(() -> userRepository.findByUsername(username))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optionalEntity -> Mono.justOrEmpty(optionalEntity.map(this::toDomain)));
    }

    @Override
    public Mono<UserSecurity> save(UserSecurity userSecurity) {
        return Mono.fromCallable(() -> {
            //TODO: Toda esta logica se deja en el adapter por simplicidad del ejemplo, pero en un proyecto real deberia estar en el use case y dejar el adapter limpio sin llamados extras

            UserSecurityEntity entity = UserSecurityEntity.builder()
                    .id(userSecurity.getId())
                    .username(userSecurity.getUsername())
                    .password(userSecurity.getPassword())
                    .build();

            // Buscar las entidades de rol existentes por id para asociarlas al usuario a través de UserRoles
            List<UserRolesEntity> userRoles = userSecurity.getRoles() != null
                    ? userSecurity.getRoles().stream()
                    .map(role -> {
                        RoleEntity roleEntity = roleRepository.findById(role.getId())
                                .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + role.getName()));
                        return UserRolesEntity.builder()
                                .user(entity)
                                .role(roleEntity)
                                .build();
                    })
                    .toList()
                    : Collections.emptyList();

            entity.setUserRoles(userRoles);

            UserSecurityEntity saved = userRepository.save(entity);
            return toDomain(saved);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Convierte una entidad JPA a modelo de dominio, incluyendo roles y permisos anidados
     */
    private UserSecurity toDomain(UserSecurityEntity entity) {
        List<Role> roles = entity.getUserRoles() != null
                ? entity.getUserRoles().stream()
                .map(userRole -> this.roleToDomain(userRole.getRole()))
                .toList()
                : Collections.emptyList();

        return UserSecurity.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .password(entity.getPassword())
                .roles(roles)
                .build();
    }

    private Role roleToDomain(RoleEntity entity) {
        List<Permission> permissions = entity.getRolePermissions() != null
                ? entity.getRolePermissions().stream()
                        .map(RolePermissionsEntity::getPermission)
                        .map(this::permissionToDomain)
                        .toList()
                : Collections.emptyList();

        return Role.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .permissions(permissions)
                .build();
    }

    private Permission permissionToDomain(PermissionEntity entity) {
        return Permission.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .build();
    }
}
