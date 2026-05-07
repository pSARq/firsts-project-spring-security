package co.com.springsecurity.api.config;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/*
//El plugin de bancolombia ya trae algunas cabeceras de seguridad,
//pero es recomendable agregar algunas adicionales para mejorar la seguridad de la aplicación.
//Son todas las cabeceras que estan comentadas
@Component
public class SecurityHeadersConfig implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        HttpHeaders headers = exchange.getResponse().getHeaders();
        headers.set("Content-Security-Policy", "default-src 'self'; frame-ancestors 'self'; form-action 'self'");
        headers.set("Strict-Transport-Security", "max-age=31536000;");
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("Server", "");
        headers.set("Cache-Control", "no-store");
        headers.set("Pragma", "no-cache");
        headers.set("Referrer-Policy", "strict-origin-when-cross-origin");
        return chain.filter(exchange);
    }
}*/

@Component
public class SecurityHeadersConfig implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        HttpHeaders headers = exchange.getResponse().getHeaders();

        // Evita la carga de contenido desde fuentes externas (mitiga XSS, inyecciones de scripts, etc.)
        // Ejemplo: evita que un atacante cargue un script malicioso desde otro dominio.
        headers.set("Content-Security-Policy", // Esta cabecera define políticas de seguridad para el contenido cargado en la aplicación
                "default-src 'self'; " + //Solo permite recursos del mismo origen
                "script-src 'self' 'unsafe-inline'; " + //Scripts solo del mismo origen y en línea (necesario para algunas funciones)
                "style-src 'self' 'unsafe-inline'; " + //Estilos de mismo origen e inline
                "img-src 'self' data:; " + //Imágenes solo del mismo origen y codificadas en data URLs
                "font-src 'self'; " + //Fuentes solo del mismo origen
                "connect-src 'self'; " + //Conexiones solo al mismo origen (API, WebSockets, etc.)
                "frame-ancestors 'none'; " + // Previene que el sitio se embeba (clickjacking)
                "form-action 'self'; " + //Formularios solo pueden enviar datos al mismo origen
                "base-uri 'self'; " + // Evita que se cambie la URL base
                "object-src 'none'"); //No permite objetos embebidos (flash, etc.)

        // Fuerza que todo se comunique por HTTPS (evita ataques tipo Man-in-the-Middle y downgrade)
        // Ejemplo: evita que un atacante en una red pública capture datos porque fuerza HTTPS.
        // Para esta cabecera, es importante que la aplicación esté configurada para servir contenido a través de HTTPS.
        // y se debe agregar el certificado SSL correspondiente. Ademas aun asi es insegura la primera vez que se accede a la aplicación
        // porque aun no se ha establecido una conexión segura. Y para poder establecer una conexión segura
        // la aplicación se puede agregar a la lista de dominios seguros del navegador (HSTS) a traves de https://hstspreload.org/
        headers.set("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload");

        // Evita que el navegador interprete el tipo de contenido de forma incorrecta (previene ataques de ejecución de scripts en archivos no diseñados para eso)
        // Ejemplo: evita que un archivo subido como .jpg pero con código HTML sea ejecutado.
        headers.set("X-Content-Type-Options", "nosniff");

        // Activa la protección XSS del navegador (para navegadores antiguos)
        // Nota: Los navegadores modernos ignoran esto, pero no está de más.
        headers.set("X-XSS-Protection", "1; mode=block");

        // Evita que la app sea embebida en un iframe (previene clickjacking)
        // Ejemplo: evita que un atacante cree un iframe invisible sobre botones sensibles.
        headers.set("X-Frame-Options", "DENY");

        // Oculta información del servidor (reduce fingerprinting)
        // Ejemplo: un atacante que escanea servidores verá menos información.
        headers.set("Server", "");

        // Previene almacenamiento en caché de datos sensibles
        // Ejemplo: evita que datos personales queden almacenados en el navegador o el proxy.
        headers.set("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        headers.set("Pragma", "no-cache");

        // Controla qué se comparte como cabecera Referer (protege información del origen)
        // Ejemplo: al ir de myApp.com a otro sitio, evita filtrar datos sensibles en la URL.
        headers.set("Referrer-Policy", "strict-origin-when-cross-origin");

        // Restringe el acceso a APIs del navegador (evita abuso de recursos)
        // Ejemplo: evita que se acceda al micrófono o cámara sin necesidad.
        headers.set("Permissions-Policy", "geolocation=(), microphone=(), camera=(), payment=()");

        // Limpia la data del navegador cuando se hace logout (mejora privacidad)
        // Ejemplo: después de cerrar sesión, borra cookies y cache local.
        // Esta cabecera no es estándar y no todos los navegadores la soportan, ademas no es necesaria
        // si el logout se maneja solo desde el frontend.
        // Aqui si se implemento un logout con JWT, por lo que se limpia la data del navegador
        if (exchange.getRequest().getPath().pathWithinApplication().value().contains("/api/public/auth/logout")) {
            headers.set("Clear-Site-Data", "\"cache\", \"cookies\", \"storage\"");
        }

        return chain.filter(exchange);
    }
}