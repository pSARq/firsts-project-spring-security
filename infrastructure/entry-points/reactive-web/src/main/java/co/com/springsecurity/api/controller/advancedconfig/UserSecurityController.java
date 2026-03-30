package co.com.springsecurity.api.controller.advancedconfig;

import co.com.springsecurity.dto.UserSecurityDTO;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import co.com.springsecurity.usecase.usersecurity.SaveUserSecurityUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(
        value = "/api/private/user-security",
        produces = MediaType.APPLICATION_JSON_VALUE,
        consumes = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class UserSecurityController {
    private final SaveUserSecurityUseCase saveUserSecurityUseCase;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @PostMapping(path = "/create")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Mono<UserSecurityDTO> createUserSecurity(@Valid @RequestBody UserSecurityDTO userSecurityDTO) {
        UserSecurity userSecurity = UserSecurity.builder()
                .username(userSecurityDTO.getUsername())
                .password(passwordEncoder.encode(userSecurityDTO.getPassword()))
                .roles(userSecurityDTO.getRoles())
                .authorities(userSecurityDTO.getAuthorities())
                .build();

        return saveUserSecurityUseCase.execute(userSecurity)
                .map(savedUserSecurity -> objectMapper.convertValue(savedUserSecurity, UserSecurityDTO.class));

    }
}
