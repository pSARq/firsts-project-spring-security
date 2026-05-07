package co.com.springsecurity.api.controller.basicconfig;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Endpoints privados de la configuración BÁSICA.
 * Requieren autenticación HTTP Basic (usuario/contraseña).
 * Estos endpoints demuestran cómo proteger recursos con la configuración más simple de Spring Security.
 * Ruta base: /api/basic/private/
 */
@RestController
@RequestMapping(value = "/api/basic/private", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
@Tag(name = "Básico - Endpoints Protegidos (HTTP Basic)", description = "Endpoints que requieren autenticación HTTP Basic")
@SecurityRequirement(name = "basicAuth") // Indica a Swagger que estos endpoints requieren autenticación básica
public class PrivateApiRest {

    /**
     * Endpoint protegido que requiere autenticación HTTP Basic
     * @return Mensaje con información del usuario autenticado
     */
    @GetMapping(path = "/protected/resource")
    @Operation(summary = "Recurso protegido", description = "Requiere autenticación HTTP Basic. Retorna el nombre del usuario autenticado.")
    public Mono<String> getProtectedResource() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(Authentication::getName)
                .map(username -> "Acceso protegido (HTTP Basic) concedido para: " + username);
    }

    /**
     * Otro endpoint protegido que requiere autenticación
     * @return Mensaje simple
     */
    @GetMapping(path = "/protected/data")
    @Operation(summary = "Datos protegidos", description = "Requiere autenticación HTTP Basic.")
    public Mono<String> getProtectedData() {
        return Mono.just("Estos son datos protegidos que requieren autenticación HTTP Basic");
    }

    /**
     * Endpoint protegido que requiere el rol USER
     * @return Mensaje simple
     */
    @GetMapping(path = "/protected/user")
    @Operation(summary = "Recurso solo para USER", description = "Requiere autenticación HTTP Basic + rol USER.")
    public Mono<String> getProtectedUser() {
        return Mono.just("Estos son datos protegidos que requieren autenticación HTTP Basic y rol USER");
    }
}
