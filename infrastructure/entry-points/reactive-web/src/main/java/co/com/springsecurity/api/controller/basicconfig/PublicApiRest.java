package co.com.springsecurity.api.controller.basicconfig;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Endpoints públicos de la configuración BÁSICA.
 * No requieren autenticación. Se usan para verificar que la configuración básica
 * está funcionando y para mostrar información pública.
 * Ruta base: /api/basic/public/
 */
@RestController
@RequestMapping(value = "/api/basic/public", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
@Tag(name = "Básico - Endpoints Públicos", description = "Endpoints públicos que no requieren autenticación (configuración básica)")
public class PublicApiRest {

    /**
     * Endpoint público que no requiere autenticación
     * @return Mensaje informativo
     */
    @GetMapping(path = "/info")
    @Operation(summary = "Información pública", description = "Retorna información pública sin requerir autenticación")
    public Mono<String> getPublicInfo() {
        return Mono.just("Esta es información pública accesible sin autenticación (configuración básica)");
    }

    /**
     * Otro endpoint público
     * @return Mensaje de bienvenida
     */
    @GetMapping(path = "/welcome")
    @Operation(summary = "Mensaje de bienvenida", description = "Retorna un mensaje de bienvenida público")
    public Mono<String> getWelcomeMessage() {
        return Mono.just("Bienvenido a la API (básica). Para acceder a recursos protegidos, usa HTTP Basic auth.");
    }
}
