package co.com.springsecurity.jpa.usersecurity;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSecurityJPARepository
        extends CrudRepository<UserSecurityEntity, String>, QueryByExampleExecutor<UserSecurityEntity> {

    Optional<UserSecurityEntity> findByUsername(String username);
}
