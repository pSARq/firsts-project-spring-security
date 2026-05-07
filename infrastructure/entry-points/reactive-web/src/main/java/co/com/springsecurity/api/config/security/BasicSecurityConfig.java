package co.com.springsecurity.api.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.util.matcher.PathPatternParserServerWebExchangeMatcher;

/**
 * CONFIGURACIÓN BÁSICA DE SPRING SECURITY
 *
 * Esta clase muestra la forma más sencilla de configurar Spring Security para proteger endpoints.
 * Usa autenticación HTTP Basic (usuario/contraseña en cada request vía header "Authorization: Basic base64(user:pass)").
 *
 * Se aplica SOLO a las rutas que empiezan por /api/basic/** gracias al securityMatcher.
 * Para las rutas avanzadas (JWT), ver AdvancedSecurityConfig.
 *
 * Cuándo usar HTTP Basic en proyectos reales:
 * - APIs internas entre microservicios que no están expuestas a internet
 * - Prototipos rápidos o pruebas de concepto
 * - Cuando no se necesita gestión de sesiones ni tokens
 *
 * @Order(1) asegura que esta cadena de filtros se evalúe ANTES que AdvancedSecurityConfig.
 * Si la ruta coincide con /api/basic/**, este filtro la maneja; si no, pasa a la siguiente cadena.
 *
 * Los beans compartidos (PasswordEncoder, ReactiveUserDetailsService, ReactiveAuthenticationManager)
 * se definen en SharedSecurityConfig para evitar duplicados.
 */
@Configuration
public class BasicSecurityConfig {

    @Bean
    @Order(1) // Se evalúa primero. Si la ruta es /api/basic/**, este filtro la maneja, ESTO no es necesario en un proyecto ya que solo tendria una sola configuracion de spring security
    public SecurityWebFilterChain basicSecurityFilterChain(ServerHttpSecurity http) {
        return http
                // Este filtro SOLO aplica a rutas que empiezan con /api/basic/
                // Las demás rutas serán manejadas por AdvancedSecurityConfig (@Order(2))
                .securityMatcher(new PathPatternParserServerWebExchangeMatcher("/api/basic/**"))
                .csrf(ServerHttpSecurity.CsrfSpec::disable) // Se deshabilita CSRF para APIs REST
                .authorizeExchange(exchanges -> exchanges
                        // Rutas públicas bajo el prefijo básico (no requieren autenticación)
                        .pathMatchers("/api/basic/public/**").permitAll()
                        // Solo el rol SUPER_ADMIN puede crear usuarios con la configuración básica
                        .pathMatchers("/api/basic/private/user-security/create").hasRole("SUPER_ADMIN")
                        // Solo el rol USER puede acceder a este recurso específico
                        .pathMatchers("/api/basic/private/protected/user").hasRole("USER")
                        // Todas las demás rutas bajo /api/basic/ requieren autenticación
                        .anyExchange().authenticated()
                )
                // Habilita HTTP Basic: las credenciales se envían en el header
                // Authorization: Basic base64(usuario:contraseña)
                // Desde Swagger se puede probar directamente con el botón "Authorize"
                .httpBasic(httpBasic -> {})
                // Se deshabilita formLogin porque no es necesario para APIs REST.
                // formLogin es útil para aplicaciones web con formularios HTML.
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .build();
    }
}
