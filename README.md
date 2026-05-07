# Spring Security Lab (Clean Architecture + WebFlux)

Proyecto de aprendizaje para entender Spring Security en dos niveles:

1. **Configuracion basica** con filtros nativos y `httpBasic()`.
2. **Configuracion avanzada** con JWT, refresh token rotativo y logout con revocacion.

La idea es comparar ambos enfoques en el mismo codigo para entender diferencias de complejidad, seguridad y trazabilidad.

---

## 1) Que hay en este repositorio

Es un monorepo Gradle multi-modulo con arquitectura limpia (Clean Architecture):

```text
applications/
  app-service/                  -> Arranque Spring Boot (main), ensamblado de beans
domain/
  model/                        -> Entidades/modelos de dominio, gateways y records
  usecase/                      -> Casos de uso (reglas de aplicacion)
infrastructure/
  driven-adapters/
	jpa-repository/             -> Persistencia JPA (PostgreSQL)
  entry-points/
	reactive-web/               -> API WebFlux, seguridad, filtros JWT, controladores
helpers/                        -> Utilidades compartidas para adapters
deployment/
  Dockerfile                    -> Empaquetado para despliegue
```

Modulos declarados en `settings.gradle`:

- `:app-service`
- `:model`
- `:usecase`
- `:jpa-repository`
- `:reactive-web`

---

## 2) Stack tecnologico

- Java 21
- Spring Boot 3.5
- Spring WebFlux
- Spring Security
- JWT (`jjwt`)
- PostgreSQL + JPA/Hibernate
- Gradle 8.14
- JUnit 5 + JaCoCo + PIT + Sonar

---

## 3) Arquitectura (resumen practico)

### Dominio (`domain/model`)

- Define modelos del negocio (`UserSecurity`, `Role`, `Permission`, `RefreshToken`, etc.).
- Define **gateways** (interfaces) que el dominio necesita para persistencia/infra.
- No depende de Spring ni de tecnologias externas.

### Casos de uso (`domain/usecase`)

- Implementa logica de aplicacion.
- Orquesta reglas como autenticacion, rotacion de refresh token, revocacion y validaciones.
- Depende solo de los gateways del dominio.

### Infraestructura

- `jpa-repository`: implementaciones concretas de gateways usando JPA.
- `reactive-web`: controladores HTTP, filtros de seguridad y configuracion de Spring Security.

### Aplicacion (`applications/app-service`)

- Punto de arranque (`main`).
- Ensambla todos los modulos y expone la app.

---

## 4) Seguridad: modo basico vs modo avanzado

### A) Basico (HTTP Basic)

Archivo clave: `infrastructure/entry-points/reactive-web/src/main/java/co/com/springsecurity/api/config/security/BasicSecurityConfig.java`

- Aplica solo a rutas `"/api/basic/**"`.
- Usa filtros nativos de Spring Security.
- Reglas por rol/permisos en `authorizeExchange`.
- Ideal para entender fundamentos.

Controlador ejemplo:

- `infrastructure/entry-points/reactive-web/src/main/java/co/com/springsecurity/api/controller/basicconfig/BasicUserSecurityController.java`

### B) Avanzado (JWT + refresh + logout)

Archivos clave:

- `infrastructure/entry-points/reactive-web/src/main/java/co/com/springsecurity/api/config/security/AdvancedSecurityConfig.java`
- `infrastructure/entry-points/reactive-web/src/main/java/co/com/springsecurity/api/config/security/filter/JwtAuthenticationFilter.java`
- `infrastructure/entry-points/reactive-web/src/main/java/co/com/springsecurity/api/config/security/jwt/JwtTokenProvider.java`
- `infrastructure/entry-points/reactive-web/src/main/java/co/com/springsecurity/api/controller/advancedconfig/AuthController.java`

Flujo simplificado:

1. `POST /api/public/auth/login`
   - autentica credenciales
   - emite `accessToken` + `refreshToken`
2. `POST /api/public/auth/refresh`
   - invalida refresh anterior (one-time use)
   - emite nuevo `accessToken` + nuevo `refreshToken`
3. `POST /api/public/auth/logout`
   - blacklistea el access token actual (`jti`)
   - revoca la sesion de refresh tokens del usuario

Notas importantes del modelo avanzado:

- El refresh token se guarda de forma segura (hash), no en claro.
- Se maneja revocacion para prevenir reuso de tokens.
- La relacion de sesion se hace con `userId` para consistencia relacional.

---

## 5) Endpoints de referencia

### Publicos

- `POST /api/public/auth/login`
- `POST /api/public/auth/refresh`
- `POST /api/public/auth/logout`
- Swagger: `GET /swagger-ui.html`

### Privados (JWT)

- prefijo: `"/api/private/**"`
- ejemplo: `"/api/private/user-security/create"`

### Privados (Basic)

- prefijo: `"/api/basic/**"`
- ejemplo: `"/api/basic/private/user-security/create"`

---

## 6) Configuracion local

Archivos:

- `applications/app-service/src/main/resources/application.yaml`
- `applications/app-service/src/main/resources/application-dev.yaml`

Por defecto se usa perfil `dev` y PostgreSQL local en `localhost:5432/springsecurity`.

Al iniciar en `dev`, se ejecuta `data-dev.sql` para crear roles/permisos y un usuario de prueba.

> Recomendacion: para un entorno real, mover secretos y llaves a variables de entorno o vault.

---

## 7) Como ejecutar

### Prerrequisitos

- Java 21
- PostgreSQL activo
- Variables/credenciales correctas para BD

### Arrancar la app

```powershell
Set-Location "{{RUTA_ABSOLUTA_PARA_LLEGAR_AL_PROYECTO}}\firsts-project-spring-security"
.\gradlew :app-service:bootRun
```

### Empaquetar

```powershell
Set-Location "{{RUTA_ABSOLUTA_PARA_LLEGAR_AL_PROYECTO}}\firsts-project-spring-security"
.\gradlew clean build
```

---

## 8) Pruebas

Ejecutar todo:

```powershell
Set-Location "{{RUTA_ABSOLUTA_PARA_LLEGAR_AL_PROYECTO}}\firsts-project-spring-security"
.\gradlew test
```

Ejecutar por modulo:

```powershell
Set-Location "{{RUTA_ABSOLUTA_PARA_LLEGAR_AL_PROYECTO}}\firsts-project-spring-security"
.\gradlew :usecase:test
.\gradlew :reactive-web:test
.\gradlew :jpa-repository:test
```

---

## 9) Troubleshooting rapido

- **401 en endpoints privados**
  - valida header `Authorization: Bearer <token>`
  - valida expiracion del access token
  - valida que el refresh asociado no este usado/revocado

- **Logout no invalida lo esperado**
  - confirma que el token tenga claims de sesion (`uid`, `rtid`)
  - revisa persistencia en tablas de revocacion/refresh

- **Error de conexion BD**
  - revisa `spring.datasource.*` en `application-dev.yaml`
  - confirma que exista la base `springsecurity`

- **Problemas con llaves JWT**
  - valida formato PEM de llaves RSA
  - para `dev`, revisar llaves en `application-dev.yaml`

---

## 10) Objetivo de aprendizaje sugerido

1. Probar primero `"/api/basic/**"` para entender autenticacion y autorizacion base.
2. Luego pasar a `"/api/public/auth/*"` + `"/api/private/**"` para entender JWT.
3. Simular escenarios reales:
   - refresh token reuse
   - logout y revocacion
   - permisos por rol vs permisos granulares

Con esto puedes usar este repo como laboratorio para migrar despues a proyectos mas exigentes (finanzas, salud, gobierno, etc.).


# NOTA IMPORTANTE:
- Este proyecto se finalizo con ayuda de IA, por lo cual hay inconsistencias en el codigo. 
- No maneja correctamente la separacion de capas agregando logica en partes donde no deberia como en el controlador. 
- Hay casos de uso con mas de un metodo principal y muchas responsabilidades. 
- Mezcla programacion funcional, imperativa y reactiva por eso hay muchos if o validaciones de manera funcional e 
imperativa cuando se pudieron haber hecho de manera reactiva.
- Strings o numeros quemados en codigo
- Entre otras cosas
- Pero la idea principal es clara sobre como aplicar spring security, como funcionan sus filtros, como crear nuevos filtros, 
como manejar las excepciones para estos, como aplicarlo de manera simple o real con JWT que suele ser el estandar, 
como aplicar refresh token rotativo, como aplicar revocacion de tokens en caso de logout o robo de token, etc. Adicionalmente,
se cuentan con cabeceras de seguridad mas alla de las que da el plugin de bancolombia y que pueden servir para aumentar la seguridad.
