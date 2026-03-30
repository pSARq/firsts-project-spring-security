package co.com.springsecurity.model.usersecurity.gateways;

import co.com.springsecurity.model.usersecurity.UserSecurity;
import reactor.core.publisher.Mono;

public interface UserSecurityRepository {
    Mono<UserSecurity> findByUsername(String username);
    Mono<UserSecurity> save(UserSecurity userSecurity);
}
