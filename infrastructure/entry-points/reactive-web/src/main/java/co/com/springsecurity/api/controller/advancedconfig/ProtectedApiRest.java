package co.com.springsecurity.api.controller.advancedconfig;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

/**
 * Endpoints protegidos de la configuración AVANZADA (JWT).
 * Requieren un access token JWT válido en el header "Authorization: Bearer {token}".
 * Se usan para verificar que la autenticación JWT funciona correctamente
 * y para probar la protección por roles/permisos.
 * Ruta base: /api/private/protected/
 */
@RestController
@RequestMapping(value = "/api/private/protected", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
@Tag(name = "Avanzado - Endpoints Protegidos (JWT)", description = "Endpoints que requieren autenticación JWT")
@SecurityRequirement(name = "bearerAuth") // Indica a Swagger que estos endpoints requieren Bearer token JWT
public class ProtectedApiRest {

    /**
     * Endpoint protegido que muestra información del usuario autenticado
     * incluyendo su username y sus authorities (roles + permisos)
     */
    @GetMapping(path = "/resource")
    @Operation(summary = "Recurso protegido (JWT)", description = "Requiere JWT válido. Retorna el nombre del usuario y sus authorities.")
    public Mono<String> getProtectedResource() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(auth -> {
                    String username = auth.getName();
                    String authorities = auth.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.joining(", "));
                    return "Acceso protegido (JWT) concedido para: " + username + " | Authorities: [" + authorities + "]";
                });
    }

    /**
     * Endpoint protegido que retorna datos de prueba
     */
    @GetMapping(path = "/data")
    @Operation(summary = "Datos protegidos (JWT)", description = "Requiere JWT válido.")
    public Mono<String> getProtectedData() {
        return Mono.just("Estos son datos protegidos que requieren autenticación JWT");
    }
}

