package co.com.springsecurity.jpa.rolepermissions;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePermissionsJPARepository extends CrudRepository<RolePermissionsEntity, String> {
}
