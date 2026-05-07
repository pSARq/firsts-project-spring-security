package co.com.springsecurity.api.config.security;

import co.com.springsecurity.usecase.usersecurity.ValidateUserSecurityUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

/**
 * Beans de seguridad compartidos entre la configuración básica (HTTP Basic) y avanzada (JWT).
 * Se centralizan aquí para evitar duplicar beans y asegurar que ambas configuraciones
 * usen la misma lógica de autenticación y el mismo encriptador de contraseñas.
 *
 * @EnableWebFluxSecurity y @EnableReactiveMethodSecurity se colocan aquí porque son configuraciones
 * globales que aplican a toda la aplicación, no a una cadena de filtros específica.
 */
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@RequiredArgsConstructor
public class SharedSecurityConfig {

    private static final String ROLE_PREFIX = "ROLE_";

    /**
     * Encriptador de contraseñas usando BCrypt - estándar recomendado para producción.
     * Se comparte entre la configuración básica y avanzada.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Servicio de detalles de usuario que se conecta a la base de datos para obtener
     * la información de autenticación. Se usa tanto con httpBasic (básica) como con JWT (avanzada).
     * Convierte los roles y permisos del modelo relacional a GrantedAuthority de Spring Security.
     */
    @Bean
    public ReactiveUserDetailsService userDetailsService(ValidateUserSecurityUseCase validateUserSecurityUseCase) {
        return username -> validateUserSecurityUseCase.execute(username)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found")))
                .map(userSecurity -> {
                    List<GrantedAuthority> authorities = new ArrayList<>();

                    // Extraer roles del modelo relacional (cada Role tiene un nombre y permisos asociados)
                    userSecurity.getRoles().forEach(role -> {
                        // Se agrega el rol con prefijo "ROLE_" (convención de Spring Security) solo para los roles
                        authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + role.getName()));

                        // Se agregan los permisos de cada rol como authorities (sin prefijo ROLE_)
                        if (role.getPermissions() != null) {
                            role.getPermissions().forEach(permission ->
                                    authorities.add(new SimpleGrantedAuthority(permission.getName())));
                        }
                    });

                    return new User(
                            userSecurity.getUsername(),
                            userSecurity.getPassword(),
                            authorities
                    );
                });
    }

    /**
     * Gestor de autenticación reactivo que usa el servicio de usuarios y el encriptador de contraseñas
     * para verificar credenciales. Se usa en ambas configuraciones (básica con httpBasic y avanzada con JWT).
     */
    @Bean
    public ReactiveAuthenticationManager authenticationManager(ReactiveUserDetailsService userDetailsService,
                                                               PasswordEncoder passwordEncoder) {
        UserDetailsRepositoryReactiveAuthenticationManager authManager =
                new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        authManager.setPasswordEncoder(passwordEncoder);
        return authManager;
    }
}

