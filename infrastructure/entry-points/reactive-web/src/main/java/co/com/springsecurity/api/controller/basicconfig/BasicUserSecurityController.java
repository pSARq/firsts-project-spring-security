/*
package co.com.springsecurity.api.controller.basicconfig;

import co.com.springsecurity.dto.UserSecurityDTO;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.common.base.Command;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(
        path = "/api/private/user-security",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class BasicUserSecurityController {
    private final Command<UserSecurity, UserSecurity> saveUserSecurityUseCase;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @PostMapping(path = "/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<UserSecurity> createUserSecurity(@Valid @RequestBody UserSecurityDTO userSecurityDTO) {
        UserSecurity userSecurity = objectMapper.convertValue(userSecurityDTO, UserSecurity.class);
        userSecurity = userSecurity.toBuilder()
                .password(passwordEncoder.encode(userSecurity.getPassword()))
                .build();
        return saveUserSecurityUseCase.execute(userSecurity);
    }
}
*/
