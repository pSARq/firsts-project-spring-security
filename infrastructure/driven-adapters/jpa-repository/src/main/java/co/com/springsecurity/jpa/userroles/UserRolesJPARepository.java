package co.com.springsecurity.jpa.userroles;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRolesJPARepository extends CrudRepository<UserRolesEntity, String> {
}
