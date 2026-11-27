# Cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). El proyecto usa [versionado semántico](https://semver.org/lang/es/).

## [Sin publicar]

### Agregado
- Validación en tiempo de ejecución de URLs salientes (`UrlSafety.isAllowedWebUrl` y `UrlSafetyTest`) en `LinksScreen` y `BrandSignature`.
- Pruebas automáticas de invariantes de arquitectura (`ArchitectureRulesTest`) para aislar `domain/`, evitar fugas de `data/local/` hacia `ui/` y exigir `TimeSource`.
- Tarea Gradle `:app:verifyReleaseTag` para comprobar antes de empaquetar que el tag `v*` coincida con `versionName`.
- Verificación de compilación y tests sin paquete de contenido (`-Pcontent.dir=nonexistent`) en CI.
- Pruebas unitarias de `SettingsViewModelTest` y resiliencia de lectura ante `IOException` en `DataStoreManagerTest`.

### Cambiado
- Rediseño y mejoras de accesibilidad en pantallas de inicio, estudio, historial, tarjetas, glosario, lecciones, supervivencia y ajustes.
- Pipeline de release (`.github/workflows/release.yml`) endurecido con `spotlessCheck`, `:app:lintDebug`, validación de `content/examples/os10-cctv`, verificación de tag y publicación de huella SHA-256 en las notas.
- Documentación pública ampliada (`README.md`, `SECURITY.md`, `docs/ARCHITECTURE.md`) y restauración de gobernanza (`.github/CODEOWNERS`, `.github/dependabot.yml`).

### Corregido
- Reinicio de progreso atómico en Room mediante `@Transaction` en `QuizDao.resetProgress()`.
- Recuperación segura con `emptyPreferences()` ante `IOException` al leer DataStore en `DataStoreManager`.
- Protección del fallback de navegador en `openPlayStore` para dispositivos sin tienda ni navegador instalado.

## [1.0.0] — 2026-11-18

Primera versión de App Estudio. Parte del código de Test OS-10 v1.4.0, una app de un solo temario, y lo convierte en una app de estudio para cualquier materia. El banco de aquella app (OS-10 y CCTV) se publica como ejemplo en `content/examples/os10-cctv/`.

### Agregado
- Programas de estudio definidos por un paquete JSON (`programs.json`, `questions.json`, `glossary.json`, `lessons.json`), con varios programas por paquete y selector en Inicio.
- Reglas de examen por programa: cantidad de preguntas, minutos y porcentaje de aprobación.
- `ContentValidator`: errores y advertencias del paquete, aplicados al compilar (`ContentPackTest`) y antes de instalar (`ContentSeeder`).
- Elección del paquete al compilar: `-Pcontent.dir`, `content/local/` o el demo de `content/sample/`.
- Ejemplo OS-10/CCTV (544 preguntas, glosario y lecciones) en `content/examples/os10-cctv/`, validado en CI.
- Paquete demo con dos programas: cultura general y programación con Kotlin y Git.
- Práctica por área directa desde Estudiar.
- Lecciones y enlaces por programa, visibles solo si el programa los trae.
- Identidad d1: ícono adaptativo vectorial con capa monocromática y paleta verde derivada del logo, con contraste AA verificado por `ThemeContrastTest`.
- `brand.appName` y `brand.playStoreListed` en `gradle.properties`.
- Documentación: README, `docs/ARCHITECTURE.md` con ADR, `docs/DIAGRAMS.md`, `docs/CONTENT_FORMAT.md` y `content/README.md`.

### Cambiado
- Paquete y `applicationId`: `com.dur1al.appestudio`.
- Base de datos nueva (`app_estudio.db`, Room v1): preguntas, intentos y glosario se filtran por programa.
- Los modos fijos, el manual CCTV y el portal SPD de la app anterior se reemplazan por programas, lecciones y enlaces genéricos.
- Textos de la interfaz reescritos sin referencias a un temario.
- La invitación a valorar en Google Play solo aparece con `brand.playStoreListed=true`.

### Corregido
- Las reglas de respaldo apuntan al archivo de preferencias real (`app_settings`).
