<p align="center">
  <img src="docs/assets/logo-d1.svg" width="96" alt="Logo d1">
</p>

<h1 align="center">App Estudio</h1>

<p align="center">
  <a href="https://github.com/dur1al/appEstudio-android/actions/workflows/ci.yml"><img src="https://github.com/dur1al/appEstudio-android/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <img src="https://img.shields.io/badge/licencia-Apache%202.0-blue" alt="Apache 2.0">
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+">
</p>

Una base para armar tu propia app Android de estudio con afirmaciones de verdadero o falso, sin internet, sin cuentas y sin anuncios. Yo la hice para preparar el curso de guardia de seguridad OS-10 y el de operador CCTV. Después saqué el temario del código: ahora lo que estudias vive en cuatro archivos JSON y la misma app sirve para una licencia de conducir, un ramo o una certificación. Clonas el repo, pones tus preguntas y compilas.

<!-- Capturas pendientes: inicio con selector de programa, simulacro, resultado por área, progreso. -->

## Instalarla

1. Baja el `.apk` de la [última versión](https://github.com/dur1al/appEstudio-android/releases/latest).
2. Ábrelo en el teléfono. Android te pedirá permitir instalar apps desde el navegador o el gestor de archivos que uses; es normal con cualquier APK de fuera de la tienda.
3. Requiere Android 7.0 o superior.

El APK que publico trae el paquete de demostración (cultura general y programación). Si quieres estudiar otra cosa, tienes que compilarla con tu contenido: sigue leyendo.

Para comprobar que el archivo es el mío:

```powershell
Get-FileHash .\app-estudio-v1.0.0.apk -Algorithm SHA256     # compáralo con SHA256SUMS.txt de la release
```

Huella SHA-256 del certificado de firma (compárala con `apksigner verify --print-certs`):

```
2f390e6b98415e71b652bcccce616241526752995538cc99a17e2f0a05795389
```

## Qué hace

- **Programas.** Un paquete puede traer varios (por ejemplo "Licencia B" y "Licencia A"). Cambias de uno a otro desde Inicio y cada uno guarda su progreso aparte.
- **Simulacro.** Cantidad de preguntas, minutos y porcentaje para aprobar los define el programa. Reparte las preguntas entre áreas y mitad verdaderas, mitad falsas, para que no se apruebe contestando siempre "Verdadero". Si Android cierra la app a medio examen, lo retomas.
- **Práctica y repaso.** Rondas libres, por área, o solo con las preguntas que fallas más de lo que aciertas.
- **Supervivencia y tarjetas.** Tres vidas y 30 segundos por pregunta, o leer, pensar y voltear.
- **Glosario, lecciones y enlaces.** Los tres son opcionales: si el programa no los trae, no aparecen.
- **Progreso.** Nota promedio, acierto por área y cuál es tu área más débil.

## Estudiar tus propias palabras

Esto es para quien programa un poco: hay que compilar la app, pero no hay que tocar código.

```powershell
git clone https://github.com/dur1al/appEstudio-android.git
cd appEstudio-android
Copy-Item -Recurse content\sample content\local      # tu paquete; git lo ignora
```

Edita `content\local\assets\programs.json` para declarar qué quieres aprobar:

```json
{
  "contentVersion": 1,
  "programs": [{
    "id": "licencia-b",
    "title": "Licencia clase B",
    "exam": { "questionCount": 35, "durationMinutes": 45, "passPercent": 80 },
    "modules": [{ "code": "SENALES", "title": "Señales del tránsito" }]
  }]
}
```

y tus preguntas en `questions.json`. El `id` de cada una es un número que no debe cambiar nunca: es lo que guarda tus aciertos y fallos aunque después corrijas el texto.

```json
{ "questions": [
  { "id": 1, "program": "licencia-b", "module": "SENALES", "isTrue": false,
    "text": "Una línea amarilla continua permite adelantar si no viene nadie.",
    "explanation": "La línea continua prohíbe adelantar aunque el camino esté libre." }
] }
```

Valida antes de instalar y compila:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*ContentPackTest*"
.\gradlew.bat :app:installDebug
```

El validador avisa de ids repetidos, áreas que no existen, textos vacíos y bancos con demasiadas verdaderas. Un paquete con errores no se instala, y la app lo dice en vez de quedarse a medias. Todos los campos están en [`docs/CONTENT_FORMAT.md`](docs/CONTENT_FORMAT.md) y hay una guía más lenta en [`content/README.md`](content/README.md).

## Ejemplos incluidos

| Paquete | Qué es | Cómo compilarlo |
| :--- | :--- | :--- |
| [`content/sample`](content/sample/assets) | Demo inventado: cultura general y programación. Es lo que se usa por defecto. | `.\gradlew.bat :app:installDebug` |
| [`content/examples/os10-cctv`](content/examples/os10-cctv) | El banco original: 544 preguntas de guardia OS-10 y CCTV (Chile), glosario y lecciones. | `.\gradlew.bat "-Pcontent.dir=content/examples/os10-cctv" :app:installDebug` |

El de OS-10 es material de estudio mío, no oficial. La normativa cambia; contrástalo con el texto vigente.

Gradle busca el paquete en este orden: `-Pcontent.dir`, luego `content/local`, luego `content/sample`.

## Por qué está hecha así

- **Sin permiso de internet, y se comprueba.** La tarea `verifyNoInternetPermission` lee el manifest final de release y falla si alguna dependencia agrega `INTERNET`. Corre en CI.
- **El contenido se elige al compilar, no en el teléfono.** Así la app no necesita permisos de archivos y el CI puede validar el banco antes de que llegue a nadie. El costo es que quien no programa no puede cargar el suyo; importar paquetes desde la app es lo siguiente que haría.
- **Tres capas.** `ui`, `domain` (Kotlin puro) y `data`; las dependencias apuntan a `domain`. Cada pantalla tiene un ViewModel con un único `StateFlow`.
- **El tiempo es inyectable** (`TimeSource`), por eso el temporizador del examen se prueba sin esperar.
- **La base de datos (Room) parte en la versión 1.** Los programas no se guardan en ella: son contenido del APK.

Los diagramas y las decisiones con sus alternativas están en [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) y [`docs/DIAGRAMS.md`](docs/DIAGRAMS.md).

Stack: Kotlin, Jetpack Compose con Material 3, Hilt, Room, DataStore, kotlinx.serialization, JUnit 4. `minSdk` 24, `targetSdk` 36.

## Desarrollo

Necesitas Android Studio (usa su JetBrains Runtime 21) y el SDK 36. En Windows, si `JAVA_HOME` no está definido:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

| Para | Comando |
| :--- | :--- |
| Verificar todo (lo mismo que CI) | `.\gradlew.bat spotlessCheck :app:lintDebug :app:testDebugUnitTest :app:verifyNoInternetPermission` |
| Dar formato | `.\gradlew.bat spotlessApply` |
| Probar la app sin contenido | `.\gradlew.bat "-Pcontent.dir=nonexistent" :app:installDebug` |
| APK de release firmado | `.\gradlew.bat :app:assembleRelease` (necesita `keystore.properties`, ver más abajo) |

### Firmar un release

```powershell
keytool -genkeypair -v -keystore app\release.jks -alias appestudio -keyalg RSA -keysize 4096 -validity 10000
Copy-Item keystore.properties.template keystore.properties     # completa tus datos
```

`keystore.properties` y `*.jks` están en `.gitignore`. Guarda una copia del keystore fuera del repo: si lo pierdes, nadie podrá actualizar la app instalada. En CI, `release.yml` firma con los secrets `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` y `SIGNING_KEY_PASSWORD` cuando subes un tag `v*`.

## Limitaciones

- Solo verdadero o falso.
- Interfaz en español, sin traducciones.
- No hay pruebas instrumentadas de interfaz; la lógica está cubierta con pruebas JVM.
- Todavía no hay capturas en este README.

Para colaborar, mira [`CONTRIBUTING.md`](CONTRIBUTING.md). Las vulnerabilidades, por [`SECURITY.md`](SECURITY.md).

## Licencia

Código bajo [Apache 2.0](LICENSE). El nombre, el logo d1 y la identidad del autor quedan fuera de la licencia: ver [`TRADEMARKS.md`](TRADEMARKS.md) y [`NOTICE`](NOTICE).
