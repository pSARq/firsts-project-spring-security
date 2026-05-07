package co.com.springsecurity.jpa.revokedtoken;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RevokedTokenJPARepository extends CrudRepository<RevokedTokenEntity, String> {
    boolean existsByJti(String jti);
}

