# Cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). El proyecto usa [versionado semántico](https://semver.org/lang/es/).

## [1.0.0] — Sin publicar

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
