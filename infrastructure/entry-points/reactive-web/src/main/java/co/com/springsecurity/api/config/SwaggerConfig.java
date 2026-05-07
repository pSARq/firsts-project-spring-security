package co.com.springsecurity.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Swagger/OpenAPI para documentar y probar los endpoints de la API.
 *
 * Acceder a la documentación interactiva en: http://localhost:8080/swagger-ui.html
 * Acceder al JSON de la especificación en: http://localhost:8080/v3/api-docs
 *
 * Se definen dos esquemas de seguridad para probar ambas configuraciones:
 * - bearerAuth: para endpoints avanzados protegidos con JWT (Authorization: Bearer {token})
 * - basicAuth: para endpoints básicos protegidos con HTTP Basic (Authorization: Basic base64(user:pass))
 *
 * Cada controlador indica qué esquema de seguridad usa con la anotación @SecurityRequirement.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Security - Proyecto de Referencia")
                        .description(
                                "API de referencia para configurar Spring Security en proyectos Spring Boot WebFlux.\n\n" +
                                "**Incluye dos configuraciones que funcionan simultáneamente:**\n\n" +
                                "- **Básica (HTTP Basic):** Endpoints bajo `/api/basic/` protegidos con usuario/contraseña.\n" +
                                "- **Avanzada (JWT):** Endpoints bajo `/api/public/` y `/api/private/` protegidos con tokens JWT.\n\n" +
                                "**Flujo de la configuración avanzada:**\n" +
                                "1. `POST /api/public/auth/login` → obtener accessToken + refreshToken\n" +
                                "2.  Usar el accessToken como Bearer token en endpoints privados\n" +
                                "3. `POST /api/public/auth/refresh` → obtener nuevos tokens antes de que expire el accessToken\n" +
                                "4. `POST /api/public/auth/logout` → invalidar tokens (blacklist)\n\n" +
                                "**Flujo de la configuración básica:**\n" +
                                "1. Enviar usuario:contraseña en el header Authorization: Basic base64(user:pass)\n" +
                                "2. Probar endpoints bajo `/api/basic/`"
                        )
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Spring Security Reference Project")))
                .components(new Components()
                        // Esquema para autenticación JWT (configuración avanzada)
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Access token JWT obtenido desde POST /api/public/auth/login"))
                        // Esquema para autenticación HTTP Basic (configuración básica)
                        .addSecuritySchemes("basicAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")
                                        .description("Autenticación HTTP Basic (usuario:contraseña)")));
    }
}

