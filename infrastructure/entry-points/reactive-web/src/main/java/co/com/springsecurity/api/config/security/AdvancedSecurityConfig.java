package co.com.springsecurity.api.config.security;

import co.com.springsecurity.api.config.security.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

//Esta clase normalmente se puede llamar `SecurityConfig` o `WebSecurityConfig`,
// pero aquí se ha nombrado `AdvancedSecurityConfig` para reflejar que incluye
// configuraciones avanzadas como JWT y autenticación reactiva. Necesarias como para la seguridad de un banco.
//
// Los beans compartidos (PasswordEncoder, ReactiveUserDetailsService, ReactiveAuthenticationManager)
// se definen en SharedSecurityConfig para que también los use BasicSecurityConfig.
// Las anotaciones @EnableWebFluxSecurity y @EnableReactiveMethodSecurity también están en SharedSecurityConfig.
@Configuration
public class AdvancedSecurityConfig {

    /**
     * Configuración principal de seguridad avanzada (JWT) que define las reglas de acceso y filtros.
     * @Order(2) hace que se evalúe DESPUÉS de BasicSecurityConfig. Si la ruta NO coincide con
     * /api/basic/**, esta cadena la maneja (es el fallback).
     */
    @Bean
    @Order(2) // Fallback: maneja todas las rutas que NO sean /api/basic/**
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
                        // Rutas de Swagger/OpenAPI - se permiten sin autenticación para poder probar la API
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/webjars/**").permitAll()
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
