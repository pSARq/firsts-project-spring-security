package co.com.springsecurity.jpa.role;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleJPARepository extends CrudRepository<RoleEntity, String> {
}

