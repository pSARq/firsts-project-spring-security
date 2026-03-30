package co.com.springsecurity.api.config.security;

import co.com.springsecurity.api.config.security.filter.JwtAuthenticationFilter;
import co.com.springsecurity.api.config.security.jwt.JwtTokenProvider;
import co.com.springsecurity.usecase.usersecurity.ValidateUserSecurityUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

//Esta clase normalmente se puede llamar `SecurityConfig` o `WebSecurityConfig`,
// pero aquí se ha nombrado `AdvancedSecurityConfig` para reflejar que incluye
// configuraciones avanzadas como JWT y autenticación reactiva. Necesarias como para la seguridad de un banco
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@RequiredArgsConstructor
//@EnableMethodSecurity(
        //securedEnabled = true, //La propiedad securedEnabled permite utilizar la anotación @Secured .
        //jsr250Enabled = true //La propiedad jsr250Enabled autoriza los métodos, clases e interfaces anotados con @RolesAllowed, @PermitAll, y @DenyAll.
//)
public class AdvancedSecurityConfig {
    private final JwtTokenProvider jwtTokenProvider;

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String ROLE_PREFIX = "ROLE_";

    /**
     * Encriptador de contraseñas utilizando BCrypt, que es el estándar
     * recomendado para aplicaciones de producción
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Servicio de detalles de usuario que se conecta a nuestra base de datos
     * para obtener la información de autenticación
     */
    /*@Bean
    public ReactiveUserDetailsService userDetailsService(Query<String, UserSecurity> validateUserSecurityUseCase) {
        return username -> validateUserSecurityUseCase.execute(username)
                .next()
                .map(userSecurity -> User.withUsername(userSecurity.getUsername())
                        .password(userSecurity.getPassword())
                        .roles(userSecurity.getRoles().toArray(new String[0]))
                        .authorities(userSecurity.getAuthorities().toArray(new String[0]))
                        .build())
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found: " + username)));
    }*/

    @Bean
    public ReactiveUserDetailsService userDetailsService(ValidateUserSecurityUseCase validateUserSecurityUseCase) {
        return username -> validateUserSecurityUseCase.execute(username)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found: " + username)))
                .map(userSecurity -> {
                    // Estos son los roles del usuario, se agregan como autoridades tambien, pero es comun usar el prefijo "ROLE_"
                    List<GrantedAuthority > authorities = userSecurity.getRoles().stream()
                            .map(role -> new SimpleGrantedAuthority(ROLE_PREFIX + role))
                            .collect(Collectors.toList());

                    // Se agregan los permisos (authorities) como están
                    authorities.addAll(userSecurity.getAuthorities().stream()
                            .map(SimpleGrantedAuthority::new)
                            .toList());

                    return new User(
                            userSecurity.getUsername(),
                            userSecurity.getPassword(),
                            authorities
                    );
                });
    }

    /**
     * Se crea un gestor de autenticación reactivo que utiliza el servicio de usuarios y el metodo de encriptación de contraseñas
     * para verificar las credenciales del usuario.
     */
    @Bean
    public ReactiveAuthenticationManager authenticationManager(ReactiveUserDetailsService userDetailsService,
                                                               PasswordEncoder passwordEncoder) {
        UserDetailsRepositoryReactiveAuthenticationManager authManager =
                new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        authManager.setPasswordEncoder(passwordEncoder);
        return authManager;
    }

/*

// Toda la logica que esta comentada es una forma de agregar un filtro de autenticación JWT para que retorne un token JWT
// Pero no es necesario, ya que normalmente se utiliza un controlador para manejar el login y generar el token JWT.
// En este caso el controlador `AuthController` maneja el login y genera el token JWT.

//    Manejador de éxito de autenticación que genera un token JWT
    @Bean
    public ServerAuthenticationSuccessHandler authenticationSuccessHandler() {
        return (webFilterExchange, authentication) -> {
            String token = jwtTokenProvider.generateToken(authentication);
            webFilterExchange.getExchange().getResponse().getHeaders().add(AUTHORIZATION_HEADER, BEARER_PREFIX + token);
            return Mono.empty();
        };
    }

//    * Manejador  de autenticación fallida
    @Bean
    public ServerAuthenticationFailureHandler authenticationFailureHandler() {
        return (webFilterExchange, authentication) -> Mono.error(
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
    }


//     * Metodo que configura el filtro de autenticación para manejar el login.
//     * Indica que debe de suceder cuando se haga una petición POST al endpoint `/api/public/auth/login` y esta
//     * sea exitosa o falle.
    @Bean
    public AuthenticationWebFilter authenticationWebFilter(ReactiveAuthenticationManager authenticationManager) {
        AuthenticationWebFilter filter = new AuthenticationWebFilter(authenticationManager);
        filter.setAuthenticationSuccessHandler(authenticationSuccessHandler());
        filter.setAuthenticationFailureHandler(authenticationFailureHandler());

        // Solo aplica este filtro al endpoint de login
        filter.setRequiresAuthenticationMatcher(
                ServerWebExchangeMatchers.pathMatchers("POST", "/api/public/auth/login"));

        return filter;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
                                                         AuthenticationWebFilter authenticationFilter,
                                                         JwtAuthenticationFilter jwtAuthFilter) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable) // Deshabilitamos CSRF ya que no es necesario en APIs REST porque generalmente se utilizan tokens JWT
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable) // Deshabilitamos autenticación básica HTTP porque utlizaremos JWT que es más seguro y flexible
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable) // Deshabilitamos el inicio de sesión basado en formularios, ya que utilizaremos JWT para la autenticación
                .logout(ServerHttpSecurity.LogoutSpec::disable) // Deshabilitamos el cierre de sesión, ya que con JWT no es necesario un endpoint de logout
                .authorizeExchange(exchanges -> exchanges
                        // Rutas públicas que no requieren autenticación
                        .pathMatchers("/api/public/**").permitAll()
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/h2/**").permitAll()

                        // Rutas de autenticación que requieren autenticación y que no existen en el proyecto pero se dejan como ejemplo
                        // Rutas específicas para operaciones bancarias
                        .pathMatchers("/api/private/accounts/**").hasRole("USER")
                        .pathMatchers("/api/private/transactions/**").hasRole("USER")
                        .pathMatchers("/api/private/transfers/**").hasRole("USER")

                        // Rutas para administración
                        .pathMatchers("/api/private/admin/**").hasRole("ADMIN")
                        .pathMatchers("/api/private/user-security/**").hasRole("ADMIN")

                        // Rutas para administradores de sistema
                        .pathMatchers("/api/private/system/**").hasRole("SYSTEM_ADMIN")

                        // Todas las demás rutas requieren autenticación
                        .anyExchange().authenticated()
                )
                // Agregamos el filtro de autenticación JWT
                .addFilterAt(jwtAuthFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                // Agregamos el filtro para procesar el login
                .addFilterAt(authenticationFilter, SecurityWebFiltersOrder.FORM_LOGIN)
                .exceptionHandling(exceptionHandlingSpec -> exceptionHandlingSpec
                        .authenticationEntryPoint((exchange, ex) -> Mono.error(
                                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticación requerida")
                        ))
                        .accessDeniedHandler((exchange, denied) -> Mono.error(
                                new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso denegado")
                        ))
                )
                .build();
    }
*/

    /**
     * Configuración principal de seguridad que define las reglas de acceso y filtros
     */
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
                                                         JwtAuthenticationFilter jwtAuthFilter) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable) // Se deshabilita CSRF ya que no es necesario en APIs REST porque generalmente se utilizan tokens JWT
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable) // Se deshabilita autenticación básica HTTP porque se utiliza JWT que es más seguro y flexible
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable) // Se deshabilita el inicio de sesión basado en formularios, ya que utilizaremos JWT para la autenticación
                .logout(ServerHttpSecurity.LogoutSpec::disable) // Se deshabilita el cierre de sesión, ya que con JWT no es necesario un endpoint de logout
                // Se agrega el filtro de autenticación JWT
                .addFilterAt(jwtAuthFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .authorizeExchange(exchanges -> exchanges
                        // Rutas públicas que no requieren autenticación
                        .pathMatchers("/api/public/**", "/actuator/**", "/h2/**").permitAll()
                        /* Ejemplo de como se puede colocar una ruta que requiere autenticación, pero se puede usar tambien
                        alguna anotación en el controlador como @PreAuthorize o @Secured.
                        @PreAuthorize("hasRole('ROLE_VIEWER')") filtra usando SpEL
                        @PostAuthorize() similar a @PreAuthorize pero se aplica después de que el método se ha ejecutado
                        @Secured() similar a @PreAuthorize pero solo permite roles, no permisos
                        @PreFilter() filtra los elementos de una colección antes de que se ejecute el método. No restringe el acceso a la ruta, pero si filtra los datos que se envían al método
                        @PostFilter() filtra los elementos de una colección después de que se ha ejecutado el método. No restringe el acceso a la ruta, pero si filtra los datos que se devuelven del método

                        .pathMatchers("/api/private/user-security/create").hasAuthority("SUPER_AUTHORITY")
                        */

                        // Todas las demás rutas requieren autenticación
                        .anyExchange().authenticated()
                )
                .exceptionHandling(exceptionHandlingSpec -> exceptionHandlingSpec
                        .accessDeniedHandler((exchange, denied) -> Mono.error(
                                new ResponseStatusException(HttpStatus.FORBIDDEN)
                        ))
                        .authenticationEntryPoint((exchange, ex) -> Mono.error(
                                new ResponseStatusException(HttpStatus.UNAUTHORIZED)
                        ))
/*                        .accessDeniedHandler((exchange, denied) ->
                                writeJsonResponse(exchange, HttpStatus.FORBIDDEN, "Acceso denegado")
                        )
                        .authenticationEntryPoint((exchange, ex) ->
                                writeJsonResponse(exchange, HttpStatus.UNAUTHORIZED, "Autenticación requerida o token inválido")
                        )*/
                )
                .build();
    }

    // Se puede utilizar este método para escribir una respuesta JSON personalizada, pero segun leyendo en algunas
    // fuentes no es tan recomendable dar un mensaje detallado de error en las respuestas de error de seguridad,
    // ya que puede exponer información sensible a los posibles atacantes. En su lugar, se recomienda
    // utilizar mensajes genéricos y ya con el codigo de estado HTTP se puede identificar el tipo de error.
    private Mono<Void> writeJsonResponse(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = String.format("{\"status\":%d,\"message\":\"%s\"}", status.value(), message);
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
