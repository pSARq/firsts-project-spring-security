package co.com.springsecurity.api.controller.basicconfig;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/public", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
public class PublicApiRest {

    /**
     * Endpoint público que no requiere autenticación
     * @return Mensaje informativo
     */
    @GetMapping(path = "/info")
    public Mono<String> getPublicInfo() {
        return Mono.just("Esta es información pública accesible sin autenticación");
    }

    /**
     * Otro endpoint público
     * @return Mensaje de bienvenida
     */
    @GetMapping(path = "/welcome")
    public Mono<String> getWelcomeMessage() {
        return Mono.just("Bienvenido a nuestra API. Para acceder a recursos protegidos, debes autenticarte.");
    }
}
