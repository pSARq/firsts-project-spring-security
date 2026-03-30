package co.com.springsecurity.jpa.usersecurity;

import co.com.springsecurity.jpa.helper.AdapterOperations;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.model.usersecurity.gateways.UserSecurityRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class UserSecurityRepositoryAdapter
        extends AdapterOperations<UserSecurity, UserSecurityEntity, String, UserSecurityJPARepository>
        implements UserSecurityRepository {

    public UserSecurityRepositoryAdapter(UserSecurityJPARepository repository, ObjectMapper mapper) {
        super(repository, mapper, userSecurityEntity -> mapper.map(userSecurityEntity, UserSecurity.class));
    }

    @Override
    public Mono<UserSecurity> findByUsername(String username) {
        return Mono.justOrEmpty(repository.findByUsername(username))
                .map(super::toEntity);
    }
}
