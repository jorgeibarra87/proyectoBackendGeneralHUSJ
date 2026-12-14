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
├── traslados/                 # módulo "traslados internos"
│   └── com.husj.general.traslados
├── talentohumano/             # módulo "talento humano" (retiro/activación de usuarios)
│   └── com.husj.general.talentohumano
├── app/                       # aplicación arrancable (única) que ensambla todo
│   ├── com.husj.general.GeneralApplication
│   └── resources/application.properties
└── ...
```

- `app` es el **único** módulo con el plugin `org.springframework.boot` (produce el jar ejecutable y `bootRun`).
- `core` y `traslados` son **librerías** (`java-library`) que `app` incluye.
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
  El módulo traslados usa `/api-dinamica/traslados-internos` (para coincidir con
  la ruta que ya consume el frontend).
- **DataSources**: cada módulo define sus propios `DataSource`/`JdbcTemplate` con
  **nombres de únicos** (usa `@Qualifier`, evita `@Primary`). Si un segundo
  módulo necesita una BD, usa un nombre distinto (ej. `otroExternalDataSource`).
- **Configuración compartida** (seguridad, CORS, excepciones, utilidades) va en `core`.

## Configuración de conexiones y secretos

Las **contraseñas**. Se manejan así:

- `application.properties` (se sube a Git): solo configuración no sensible y
  referencias a variables de entorno (ej. `${SQLSERVER_DINAMICA_PASSWORD:}`).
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
- `SQLSERVER_DINAMICA_PASSWORD=...`
- `POSTGRES_QUITADOS_PASSWORD=...`
- `POSTGRES_TALENTO_HUMANO_PASSWORD=...`

### DataSources

- SQL Server (Dinámica, solo lectura): `spring.datasource.external.*`
- PostgreSQL (traslados - tabla de quitados): `spring.datasource.quitados.*`
- PostgreSQL (talento humano - tabla de traza): `spring.datasource.talentohumano-traza.*`
