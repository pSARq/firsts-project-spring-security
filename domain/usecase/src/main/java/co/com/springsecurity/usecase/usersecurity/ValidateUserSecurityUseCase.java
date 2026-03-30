package co.com.springsecurity.usecase.usersecurity;

import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.model.usersecurity.gateways.UserSecurityRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ValidateUserSecurityUseCase {

    private final UserSecurityRepository userSecurityRepository;

    public Mono<UserSecurity> execute(String username) {
        return userSecurityRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new RuntimeException("User not exist: " + username)));
    }
}
