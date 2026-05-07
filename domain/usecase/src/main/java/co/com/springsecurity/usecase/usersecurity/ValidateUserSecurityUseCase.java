package co.com.springsecurity.usecase.usersecurity;

import co.com.springsecurity.exception.UserNotFoundException;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.model.usersecurity.gateways.UserSecurityRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ValidateUserSecurityUseCase {

    private final UserSecurityRepository userSecurityRepository;

    public Mono<UserSecurity> executeById(String userId) {
        return userSecurityRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Usuario no encontrado")));
    }

    public Mono<UserSecurity> execute(String username) {
        return userSecurityRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Usuario no encontrado")));
    }
}
