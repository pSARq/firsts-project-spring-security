package co.com.springsecurity.usecase.usersecurity;

import co.com.springsecurity.exception.UserAlreadyExistsException;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.model.usersecurity.gateways.UserSecurityRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class SaveUserSecurityUseCase {
    private final UserSecurityRepository userSecurityRepository;

    public Mono<UserSecurity> execute(UserSecurity userSecurity) {
        return userSecurityRepository.findByUsername(userSecurity.getUsername())
                .flatMap(existingUser -> Mono.error(new UserAlreadyExistsException("Usuario ya existe")))
                .switchIfEmpty(Mono.defer(() -> userSecurityRepository.save(userSecurity)))
                .cast(UserSecurity.class);
    }
}
