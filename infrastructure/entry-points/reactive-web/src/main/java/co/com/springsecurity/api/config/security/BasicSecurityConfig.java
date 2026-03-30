/*
package co.com.springsecurity.api.config.security;

import co.com.springsecurity.common.base.Query;
import co.com.springsecurity.model.usersecurity.UserSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

//*EN ESTA CLASE SE MUESTRA UNA CONFIGURACION BASICA DE SPRING SECURITY
//* PARA PODER PROTEGER LOS DIFERENTES SERVICIOS QUE EXPONE EL API
//* YA SEA POR UN ROL ESPECIFICO O SIMPLEMENTE QUE EL USUARIO EXISTA


@Configuration
@EnableWebFluxSecurity
public class BasicSecurityConfig {


//  Encoder para las contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//    * Servicio de usuario en memoria para demostración con usuarios predefinidos.
//     * En un caso real, se conectaría a una base de datos o servicio externo
//     * @param passwordEncoder Codificador de contraseñas
//     * @return Servicio de detalles de usuario
//    @Bean
//    public MapReactiveUserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
//        UserDetails user = User.builder()
//                .username("usuario")
//                .password(passwordEncoder.encode("password"))
//                .roles("USER")
//                .build();
//
//        UserDetails admin = User.builder()
//                .username("admin")
//                .password(passwordEncoder.encode("adminpass"))
//                .roles("USER", "ADMIN")
//                .build();
//
//        return new MapReactiveUserDetailsService(user, admin);
//    }


//     * Servicio de detalles de usuario reactivo que utiliza un caso de uso.
//     * Este servicio se conecta a un repositorio de usuarios para obtener los detalles del usuario.
//     *
//     * @param validateUserSecurityUseCase Caso de uso para validar la seguridad del usuario
//     * @return Servicio de detalles de usuario reactivo
    @Bean
    public ReactiveUserDetailsService userDetailsService(Query<String, UserSecurity> validateUserSecurityUseCase) {
        return username -> validateUserSecurityUseCase.execute(username)
                .next()
                .map(userSecurity -> User.withUsername(userSecurity.getUsername())
                        .password(userSecurity.getPassword())
                        .roles(userSecurity.getRoles().toArray(new String[0]))
                        .build())
                .switchIfEmpty(Mono.error(new RuntimeException("User not found: " + username)));
    }

//     * Configuración del filtro de seguridad para las peticiones HTTP
//     *
//     * @param http Configuración del servidor HTTP
//     * @return Cadena de filtros de seguridad
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        // Rutas públicas que no requieren autenticación
                        .pathMatchers("/api/public/**").permitAll()
                        // Rutas de actuator (monitoreo) accesibles sin autenticación
                        .pathMatchers("/actuator/**").permitAll()
                        // Solo el rol ADMIN puede crear usuarios
                        .pathMatchers("/api/private/user-security/create").hasRole("ADMIN")
                        // Solo el rol USER puede acceder a los recursos privados
                        .pathMatchers("/api/private/protected/user").hasRole("USER")
                        // Todas las demás rutas requieren autenticación
                        .anyExchange().authenticated()
                )
                .httpBasic(httpBasic -> {})
                .formLogin(formLogin -> {})
                .build();
    }
}

*/

