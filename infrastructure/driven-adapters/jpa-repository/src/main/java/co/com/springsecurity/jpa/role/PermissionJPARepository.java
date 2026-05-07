package co.com.springsecurity.jpa.role;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
// Actualmente los permisos se cargan automáticamente a través de la relación RoleEntity -> List<PermissionEntity> (JPA).
// Este repositorio será necesario cuando se implemente un CRUD de permisos (ej: panel de administración).
public interface PermissionJPARepository extends CrudRepository<PermissionEntity, String> {
    Optional<PermissionEntity> findByName(String name);
}

