<p align="center">
  <img src="docs/assets/logo-d1.svg" width="96" alt="Logo d1 de App Estudio">
</p>

<h1 align="center">App Estudio</h1>

<p align="center">
  <a href="https://github.com/dur1al/appEstudio-android/actions/workflows/ci.yml"><img src="https://github.com/dur1al/appEstudio-android/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/dur1al/appEstudio-android/releases"><img src="https://img.shields.io/github/v/release/dur1al/appEstudio-android?label=release" alt="Último release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-Apache%202.0-blue" alt="Apache 2.0"></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+">
  <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.2">
</p>

<p align="center">
  <a href="https://github.com/dur1al/appEstudio-android/releases/download/v1.0.0/app-estudio-v1.0.0.apk"><img src="https://img.shields.io/badge/Descargar_APK-v1.0.0-1B7F3B?style=for-the-badge&logo=android&logoColor=white" alt="Descargar APK v1.0.0"></a>
</p>

<p align="center">
  <a href="#descargar-y-probar-apk">Instalación y verificación</a> ·
  <a href="https://github.com/dur1al/appEstudio-android/releases/latest">Última versión</a>
</p>

**App Estudio** es una aplicación base Android **offline-first** para estudiar mediante afirmaciones de verdadero o falso, sin cuentas, sin publicidad, sin analítica y sin permiso de internet.

Nació para preparar el examen de guardia de seguridad OS-10 y operador CCTV en Chile; después se desacopló completamente el temario del código. Hoy funciona como una **plantilla y motor de estudio reutilizable**: cualquier materia, examen o certificación se define en archivos JSON externos elegidos al compilar, sin tocar Kotlin ni `strings.xml`.

---

## Descargar y probar (APK)

El APK publicado en GitHub Releases compila con el **paquete de demostración** (`42` preguntas repartidas en Cultura general y Programación con Kotlin y Git, `10` términos de glosario y `2` lecciones) para que puedas instalarla y recorrer todas las pantallas de inmediato.

| Archivo | Enlace |
| --- | --- |
| APK v1.0.0 (1,9 MB, Android 7.0 / API 24 o superior) | [`app-estudio-v1.0.0.apk`](https://github.com/dur1al/appEstudio-android/releases/download/v1.0.0/app-estudio-v1.0.0.apk) |
| Suma SHA-256 de la última versión | [`SHA256SUMS.txt`](https://github.com/dur1al/appEstudio-android/releases/latest/download/SHA256SUMS.txt) |
| Notas y versiones anteriores | [GitHub Releases](https://github.com/dur1al/appEstudio-android/releases) |

1. Descarga el APK. Si existe una [versión más reciente](https://github.com/dur1al/appEstudio-android/releases/latest), descarga desde ahí el APK y su `SHA256SUMS.txt`.
2. [Verifica su integridad](#verificación-de-integridad-y-firma).
3. Ábrelo en tu dispositivo Android y habilita la instalación desde el navegador o gestor de archivos.

Descarga el APK solo desde este repositorio.

### Actualizar

La app no tiene permiso de internet, así que no avisa de versiones nuevas. Para recibir el aviso, en GitHub usa **Watch → Custom → Releases**.

- Instala el APK nuevo encima del anterior, sin desinstalar: con la misma firma, Android conserva el progreso.
- Si tienes instalada una compilación propia firmada con otra clave (por ejemplo, con `installDebug`), Android rechaza el APK publicado. Hay que desinstalar primero, lo que **borra el progreso local**.

### Verificación de integridad y firma

Verifica el hash SHA-256 del APK descargado contra `SHA256SUMS.txt` publicado en el release:

```powershell
# Windows (PowerShell)
Get-FileHash .\app-estudio-v1.0.0.apk -Algorithm SHA256
```

```bash
# Linux
sha256sum -c SHA256SUMS.txt

# macOS
shasum -a 256 -c SHA256SUMS.txt
```

Para comprobar el certificado de firma, usa `apksigner` (incluido en `build-tools` del Android SDK):

```bash
apksigner verify --print-certs app-estudio-v1.0.0.apk
```

```text
Huella SHA-256 esperada del certificado de release:
2f390e6b98415e71b652bcccce616241526752995538cc99a17e2f0a05795389
```

> Contrasta siempre la huella contra la publicada en el cuerpo del release correspondiente.

---

## Qué incluye

- **Múltiples programas por paquete:** cambia entre programas desde Inicio; cada uno conserva su historial, rachas, estadísticas por área y repaso por separado.
- **Simulacro de examen:** cantidad de preguntas, duración y porcentaje de aprobación configurables por programa; reparto proporcional por áreas (método del resto mayor), balance verdadero/falso (`ExamBlueprint`) y restauración del estado y temporizador si Android cierra la app en segundo plano.
- **Práctica y repaso:** rondas libres, práctica enfocada por área y repaso inteligente priorizando las preguntas con mayor saldo de fallos.
- **Supervivencia y tarjetas:** rondas con tres vidas y 30 segundos por afirmación, o tarjetas reversibles con autoevaluación.
- **Material de apoyo opcional:** glosario con búsqueda y filtro por categoría, lecciones con autoevaluación y enlaces externos validados (`http://` / `https://`). Si un programa no declara lecciones o enlaces, sus accesos no se muestran.
- **Progreso local y accesibilidad:** persistencia en Room y DataStore con sincronización por `id` sin borrar estadísticas al actualizar contenido, tema claro/oscuro/sistema y contraste WCAG 2.1 AA verificado en tests (`ThemeContrastTest`).
- **Tolerancia a contenido vacío o inválido:** si un paquete falla la validación o no se incluye ninguno al compilar, la app abre en estado vacío controlado sin cerrar ni borrar progreso previo.

---

## Usar tu propio temario (sin tocar código)

Gradle selecciona el paquete de contenido en este orden de prioridad:
1. `-Pcontent.dir=<ruta>`
2. `content/local/` (ignorado por Git)
3. `content/sample/` (paquete demo versionado)

Si la carpeta seleccionada no contiene `assets/`, la app compila igualmente en estado vacío.

### En 4 pasos

1. Copia el paquete de muestra a `content/local`:

   ```powershell
   git clone https://github.com/dur1al/appEstudio-android.git
   cd appEstudio-android
   Copy-Item -Recurse content\sample content\local
   ```

2. Edita los JSON en `content/local/assets/` (los esquemas JSON para autocompletado y validación en el editor están en `content/schema/`):

   | Archivo | Obligatorio | Contenido |
   | --- | --- | --- |
   | `programs.json` | Sí | `schemaVersion`, `contentVersion` y lista `programs` (`id`, `title`, `description`, `exam`, `modules`, `links`) |
   | `questions.json` | Sí | Lista `questions` con `id` único y estable, `program`, `module`, `isTrue`, `text`, `explanation` y `reference` opcional |
   | `glossary.json` | No | Arreglo de `{ term, definition, category, program? }` |
   | `lessons.json` | No | `{ lessons: [...], quiz: [...] }` por programa |

3. Valida el paquete con las mismas reglas que ejecuta la app al arrancar (`ContentValidator`):

   ```powershell
   .\gradlew.bat :app:testDebugUnitTest --tests "*ContentPackTest*"
   ```

4. Compila e instala en tu dispositivo:

   ```powershell
   .\gradlew.bat :app:installDebug
   ```

Los esquemas JSON de referencia y validación están en `content/schema/`.

<details>
<summary>Ejemplo mínimo de <code>programs.json</code> y <code>questions.json</code></summary>

```json
{
  "contentVersion": 1,
  "programs": [
    {
      "id": "licencia-b",
      "title": "Licencia clase B",
      "exam": { "questionCount": 35, "durationMinutes": 45, "passPercent": 80 },
      "modules": [{ "code": "SENALES", "title": "Señales del tránsito" }]
    }
  ]
}
```

```json
{
  "questions": [
    {
      "id": 1,
      "program": "licencia-b",
      "module": "SENALES",
      "isTrue": false,
      "text": "Una línea amarilla continua permite adelantar si la vía está despejada.",
      "explanation": "La línea continua prohíbe adelantar independientemente del tránsito visible."
    }
  ]
}
```

Reglas críticas:
- Nunca reutilices el `id` de una pregunta retirada, ya que almacena las estadísticas del estudiante.
- Mantén la proporción de afirmaciones verdaderas cerca del 50 %; a partir del 65 %, `ContentValidator` emite una advertencia.

</details>

---

## Adaptar como proyecto base (Fork / White-label)

Si vas a usar **App Estudio** como base para publicar tu propia aplicación independiente:

| Qué personalizar | Dónde cambiarlo | Notas |
| --- | --- | --- |
| Identificador de la app | `app/build.gradle.kts` (`applicationId`, `namespace`) | Obligatorio cambiar ambos en forks distribuidos |
| Nombre, autor, web, soporte y Play Store | `gradle.properties` (`brand.*`) | Se inyectan como recursos Android en build time |
| Paleta de colores | `app/src/main/java/com/dur1al/appestudio/ui/theme/Color.kt` | `ThemeContrastTest` verifica contraste WCAG AA automáticamente |
| Ícono de lanzamiento y marca | `ic_launcher_*`, `ic_brand_d1.xml` y `mipmap-*` | Reemplazar el logo `d1` |
| Atribución legal | `NOTICE` | Conservar según Apache 2.0 sección 4(d) |

---

## Paquetes incluidos

| Paquete | Descripción | Comando |
| --- | --- | --- |
| `content/sample` | Paquete de muestra (`42` preguntas en 2 programas, `10` términos de glosario, `2` lecciones) | `.\gradlew.bat :app:installDebug` |
| `content/examples/os10-cctv` | Banco de ejemplo OS-10 y operador CCTV (`544` preguntas, `55` términos y `6` lecciones) | `.\gradlew.bat "-Pcontent.dir=content/examples/os10-cctv" :app:installDebug` |

El banco de ejemplo OS-10/CCTV es material de estudio personal, no oficial ni afiliado a organismos públicos; contrasta cualquier referencia legal con la normativa vigente.

---

## Arquitectura y verificaciones

Stack: **Kotlin 2.2**, **Jetpack Compose + Material 3**, **Hilt (KSP)**, **Room**, **DataStore Preferences**, **kotlinx.serialization**, **Navigation Compose** con rutas tipadas, **Spotless (ktlint)** y **JUnit 4 + kotlinx-coroutines-test**. Requiere **JDK 21** y **Android SDK 36** (`minSdk 24`, `targetSdk 36`).

Capas en `app/src/main/java/com/dur1al/appestudio/`:
- `domain/`: modelos puros, contratos de repositorio, lógica de examen (`ExamBlueprint`, `ExamRules`), validación de paquetes (`ContentValidator`), sincronización (`ContentSync`) y validación de URLs (`UrlSafety`). Sin dependencias de Android.
- `data/`: decodificación tolerante de JSON (`ContentSource`, `ContentPackLoader`, `ContentPackProvider`), base Room v1 (`QuizDatabase`, `ContentSeeder`) e implementaciones de repositorio.
- `ui/`: pantallas Compose, componentes compartidos, tema claro/oscuro y ViewModels con un único `StateFlow<UiState>` inmutable recogido con `collectAsStateWithLifecycle()`.

Verificaciones automáticas en CI y release:
- **Offline verificable:** `:app:verifyNoInternetPermission` inspecciona el manifest fusionado de release y falla si alguna dependencia agrega `android.permission.INTERNET`.
- **Fronteras de capas:** `ArchitectureRulesTest` verifica que `domain/` no importe `android.*`, `androidx.*` o `R`, que `ui/` no acceda a `data/local/`, y que no se use `System.currentTimeMillis()` ni `SystemClock` en lugar de `TimeSource`.
- **Contraste accesible:** `ThemeContrastTest` valida pares texto/fondo en temas claro y oscuro.
- **Integridad de release:** `:app:verifyReleaseTag` exige coincidencia exacta entre el tag `v*` y `versionName`.

---

## Desarrollo y publicación

En Windows (PowerShell), si `JAVA_HOME` o `ANDROID_HOME` no están definidos:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

| Tarea | Windows (PowerShell) | Linux / macOS |
| --- | --- | --- |
| Verificación completa (CI) | `.\gradlew.bat spotlessCheck :app:lintDebug :app:testDebugUnitTest :app:verifyNoInternetPermission` | `./gradlew spotlessCheck :app:lintDebug :app:testDebugUnitTest :app:verifyNoInternetPermission` |
| Aplicar formato (Spotless/ktlint) | `.\gradlew.bat spotlessApply` | `./gradlew spotlessApply` |
| Validar paquete de contenido | `.\gradlew.bat :app:testDebugUnitTest --tests "*ContentPackTest*"` | `./gradlew :app:testDebugUnitTest --tests "*ContentPackTest*"` |
| Compilar y probar sin contenido | `.\gradlew.bat "-Pcontent.dir=nonexistent" :app:testDebugUnitTest :app:assembleDebug` | `./gradlew -Pcontent.dir=nonexistent :app:testDebugUnitTest :app:assembleDebug` |
| Compilar APK debug | `.\gradlew.bat :app:assembleDebug` | `./gradlew :app:assembleDebug` |
| Compilar bundle release | `.\gradlew.bat :app:bundleRelease` | `./gradlew :app:bundleRelease` |

### Firma y publicación de releases

Para firmar localmente (sin versionar secretos; `keystore.properties` y `*.jks` están ignorados por Git):

```powershell
keytool -genkeypair -v -keystore app\release.jks -alias appestudio -keyalg RSA -keysize 4096 -validity 10000
Copy-Item keystore.properties.template keystore.properties
```

En GitHub Actions, [`.github/workflows/release.yml`](.github/workflows/release.yml) se dispara al publicar un tag `v*` coincidente con `versionName`, ejecuta las verificaciones (`verifyReleaseTag`, `spotlessCheck`, `lintDebug`, `testDebugUnitTest`, `verifyNoInternetPermission`, validación de `os10-cctv` y compilación sin contenido), firma el APK con los secrets `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` y `SIGNING_KEY_PASSWORD`, verifica el certificado con `apksigner` y publica el APK junto a `SHA256SUMS.txt`.

---

## Licencia

Código fuente bajo [Apache 2.0](LICENSE). El nombre **App Estudio**, el logo `d1` y la identidad **dur1al** quedan excluidos de la licencia según la sección 6 de Apache 2.0 y [`NOTICE`](NOTICE).
