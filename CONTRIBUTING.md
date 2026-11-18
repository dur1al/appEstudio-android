# Cómo contribuir

Gracias por querer mejorar App Estudio. Este documento resume qué cambios se aceptan y cómo prepararlos.

## Qué se acepta

- **Sí:** correcciones de errores, accesibilidad (TalkBack, contraste, tamaños táctiles), rendimiento de Compose o Room, pruebas, documentación y mejoras al formato de contenido que sean compatibles hacia atrás.
- **No:**
  - Temarios escritos en código o en `strings.xml`. Todo contenido de estudio va en un paquete JSON (ver [`docs/CONTENT_FORMAT.md`](docs/CONTENT_FORMAT.md)).
  - Dependencias o permisos que requieran internet, telemetría, analítica o publicidad.
  - Cambios de esquema de Room sin su migración y su prueba.
  - Material con derechos de terceros en el paquete demo.

## Flujo de trabajo

1. Crea una rama desde `main` con un nombre descriptivo: `fix/temporizador-pausa`, `feat/importar-paquete`, `test/survival-viewmodel`.
2. Revisa [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) para respetar las capas (`ui -> domain <- data`).
3. Escribe primero la prueba que falla y después el código.
4. Aplica formato y cabeceras de licencia:
   ```powershell
   .\gradlew.bat spotlessApply
   ```
5. Corre la verificación completa, igual a la de CI:
   ```powershell
   .\gradlew.bat spotlessCheck :app:lintDebug :app:testDebugUnitTest :app:verifyNoInternetPermission
   ```
6. Escribe commits pequeños con [Conventional Commits](https://www.conventionalcommits.org/es/v1.0.0/): `feat(alcance): resumen`, `fix`, `refactor`, `test`, `docs`, `chore`.
7. Abre un Pull Request completando la plantilla.

## Reglas de arquitectura

- **`domain` es Kotlin puro:** nada de `android.*`, `androidx.*` ni `R` en `com.dur1al.appestudio.domain`.
- **Un estado por pantalla:** cada ViewModel expone un único `StateFlow<UiState>` inmutable; las pantallas reciben estado y devuelven eventos.
- **Todo por programa:** cualquier consulta de preguntas, intentos o estadísticas recibe el `programId`.
- **Tiempo inyectable:** usa `TimeSource`, nunca el reloj del sistema directamente.
- **Colores desde el tema:** `MaterialTheme.colorScheme`; si agregas un par texto/fondo, súmalo a `ThemeContrastTest`.
- **Cambios de base de datos:** sube `QuizDatabase.VERSION`, exporta el esquema en `app/schemas/`, agrega la `Migration` a `QuizDatabase.MIGRATIONS` y su prueba instrumentada.
- **Cambios de formato de contenido:** actualiza en el mismo PR `ContentDtos.kt`, `Mappers.kt`, `content/schema/`, `docs/CONTENT_FORMAT.md` y el paquete demo.

## Licencia de las contribuciones

Al enviar un Pull Request aceptas que tu contribución se licencie bajo la [Licencia Apache 2.0](LICENSE).
