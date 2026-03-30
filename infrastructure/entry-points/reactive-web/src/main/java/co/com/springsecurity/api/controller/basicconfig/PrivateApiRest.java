package co.com.springsecurity.api.controller.basicconfig;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/private", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
public class PrivateApiRest {

    /**
     * Endpoint protegido que requiere autenticación
     * @return Mensaje con información del usuario autenticado
     */
    @GetMapping(path = "/protected/resource")
    public Mono<String> getProtectedResource() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(Authentication::getName)
                .map(username -> "Acceso protegido concedido para: " + username);
    }

    /**
     * Otro endpoint protegido que requiere autenticación
     * @return Mensaje simple
     */
    @GetMapping(path = "/protected/data")
    public Mono<String> getProtectedData() {
        return Mono.just("Estos son datos protegidos que requieren autenticación");
    }

    /**
     * Otro endpoint protegido que requiere que tenga el rol USER
     * @return Mensaje simple
     */
    @GetMapping(path = "/protected/user")
    public Mono<String> getProtectedUser() {
        return Mono.just("Estos son datos protegidos que requieren autenticación y rol USER");
    }
}
