# proyectoBackendGeneral

Backend **modular monolith** (Spring Boot 3.5 / Java 21 / Gradle) que agrupa varios
microservicios/utilitarios pequeños en un único JVM y un único deploy, con módulos
aislados por paquete, para optimizar recursos del servidor.

## Estructura

```
proyectoBackendGeneral/
├── settings.gradle.kts        # declara los módulos (include)
├── build.gradle.kts           # config común (java-library, Spring Boot, Lombok)
├── core/                      # módulo compartido: seguridad, CORS, utilidades
│   └── com.husj.general.core
├── traslados_internos_urgencias/   # módulo "traslados internos de urgencias"
│   └── com.husj.general.traslados_internos_urgencias
├── talentohumano/             # módulo "talento humano" (retiro/activación de usuarios)
│   └── com.husj.general.talentohumano
├── app/                       # aplicación arrancable (única) que ensambla todo
│   ├── com.husj.general.GeneralApplication
│   └── resources/application.properties
└── ...
```

- `app` es el **único** módulo con el plugin `org.springframework.boot` (produce el jar ejecutable y `bootRun`).
- `core`, `traslados_internos_urgencias` y `talentohumano` son **librerías** (`java-library`) que `app` incluye.
- El escaneo de componentes de Spring cubre `com.husj.general.*`, por lo que los
  controllers/services de cada módulo se registran automáticamente.

## Cómo ejecutar (local)

```bash
./gradlew :app:bootRun
```

O, en Windows:

```bat
gradlew.bat :app:bootRun
```

Puerto por defecto: `8100` (cambiable en `app/src/main/resources/application.properties`).

## Arquitectura (relación con Dinámica)

El frontend consume el microservicio de Dinámica **directamente**. Este backend **no** se
conecta a Dinámica: solo persiste sus tablas locales en PostgreSQL:

- Traslados: tabla de "quitados" (`traslado_interno_quitado`).
- Talento humano: auditoría de retiros/activaciones (`auditoria_retiro_usuario`).

Ambas tablas viven en una **única base de datos** PostgreSQL: `husjp_utilidades`.

## Cómo añadir un módulo nuevo

1. Crear la carpeta `nombre-modulo/` con su `build.gradle.kts` y su paquete
   `com.husj.general.nombremodulo`.
2. Regístrarlo en `settings.gradle.kts`:
   ```kotlin
   include("nombre-modulo")
   ```
3. Agregar la dependencia en `app/build.gradle.kts`:
   ```kotlin
   implementation(project(":nombre-modulo"))
   ```
4. Escribir los `@RestController` / `@Service` / `@Repository` bajo
   `com.husj.general.nombremodulo`. Se detectan solos.

No se necesita tocar `core` ni otros módulos.

## Convenciones

- **Paquete base**: `com.husj.general`.
- **Prefijo de rutas**: cada módulo expone sus endpoints con un prefijo propio.
  Por ejemplo, traslados_internos_urgencias usa `/api/traslados-internos` y talento humano usa
  `/api/talento-humano`.
- **Base de datos**: hay una **única base PostgreSQL** (`husjp_utilidades`) con una tabla
  por módulo (quitados y auditoría). No hace falta configuración por módulo: Spring Boot
  autoconfigura el `DataSource` y JPA desde `application.properties`.
- **Configuración compartida** (seguridad, CORS, excepciones, utilidades) va en `core`.

## Configuración de conexiones y secretos

Las **contraseñas**. Se manejan así:

- `application.properties` (se sube a Git): solo configuración no sensible y
  referencias a variables de entorno (ej. `${HUSJP_UTILIDADES_PASSWORD:}`).
- `application-local.properties` (NO se sube, está en `.gitignore`): contraseñas
  del entorno local.
- `.env.example` (se sube): plantilla con las variables de entorno necesarias.

### Ejecutar en local

El perfil `local` está activo por defecto (`spring.profiles.default=local`), así que
localmente **no hay que configurar nada**: la app carga `application-local.properties`
con las contraseñas locales.

> Si no existe `application-local.properties`, copiarlo desde los valores de entorno
> (mirar `.env.example` para saber qué variables se necesitan).

### Ejecutar en producción

En producción **NO usar el perfil `local`**. Definir las variables de entorno (secretos
de Kubernetes) y sobreescribir el perfil activo:

- `SPRING_PROFILES_ACTIVE=prod`
- `HUSJP_UTILIDADES_PASSWORD=...`

### Base de datos (PostgreSQL)

- Base única: `husjp_utilidades` (`spring.datasource.*`).
  - Tabla `traslado_interno_quitado` (traslados).
  - Tabla `auditoria_retiro_usuario` (talento humano).
