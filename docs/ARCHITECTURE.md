# Arquitectura técnica — App Estudio

## 1. Visión general

Una sola app Android (`:app`) con tres capas separadas por paquete. La regla: las dependencias apuntan hacia `domain`, y `domain` no conoce Android, Room ni Compose.

```mermaid
flowchart TB
    subgraph ui["ui/ · Compose + ViewModel"]
        Screens["screens/*Screen.kt<br/>reciben UiState y callbacks"]
        VMs["viewmodel/*ViewModel.kt<br/>StateFlow&lt;UiState&gt;"]
    end
    subgraph domain["domain/ · Kotlin puro"]
        Models["model/<br/>StudyProgram, ExamConfig, Question, Lesson, ContentPack"]
        Rules["ExamBlueprint, ExamRules, content/ContentValidator"]
        Contracts["repository/<br/>QuizRepository, ProgramRepository, LessonRepository"]
    end
    subgraph data["data/ · implementaciones"]
        Repo["repository/*Impl"]
        Seeder["local/ContentSeeder"]
        Room[("Room<br/>app_estudio.db")]
        Loader["content/ContentPackLoader"]
        Source["content/ContentSource<br/>assets JSON"]
    end
    DataStore[("DataStore<br/>app_settings")]

    Screens --> VMs --> Contracts
    VMs --> Rules
    Repo -.implementa.-> Contracts
    Repo --> Room
    Repo --> Seeder --> Loader --> Source
    Seeder --> Rules
    Seeder --> Room
    Repo --> DataStore
```

### Responsabilidades

| Pieza | Responsabilidad |
| --- | --- |
| `ContentSource` | Lee y decodifica los cuatro JSON de assets. Un archivo ausente o dañado devuelve `null`. |
| `ContentPackLoader` | Arma un `ContentPack` de dominio. Sin `programs.json` o `questions.json` no hay paquete; glosario y lecciones son opcionales. |
| `ContentValidator` | Reglas de integridad del paquete, con severidad `ERROR` (descarta el paquete) o `WARNING` (avisa). |
| `ContentPackProvider` | Único punto que entrega el paquete al resto de la app: lo lee y valida una vez por proceso y, si tiene errores, no lo entrega a nadie. |
| `ContentSync` | Decide si reinstalar: versión mayor, huella del contenido distinta o base vacía. |
| `ContentSeeder` | Instala en Room el paquete que entrega `ContentPackProvider` cuando `ContentSync` lo pide. |
| `ProgramRepositoryImpl` | Programas del paquete en memoria y el programa activo guardado en DataStore. |
| `QuizRepositoryImpl` | Preguntas, intentos, estadísticas y glosario, siempre filtrados por programa. |
| `LessonRepositoryImpl` | Lecciones de `lessons.json` por programa. No pasan por Room. |
| ViewModels | Un `StateFlow<UiState>` por pantalla; leen el programa activo y piden datos por su `id`. |

### Grafo de dependencias (Hilt)

- `AppModule` provee `QuizDatabase`, `QuizDao`, `DataStoreManager` y `TimeSource`.
- `RepositoryModule` enlaza `QuizRepository`, `ProgramRepository`, `LessonRepository` y `ContentAssets` con sus implementaciones.
- `CoroutinesModule` provee el dispatcher de IO con el calificador `@IoDispatcher`.

### Estado de pantalla

Cada ViewModel expone un único `StateFlow<UiState>` inmutable. Las pantallas lo recogen con `collectAsStateWithLifecycle()` y llaman a funciones del ViewModel; no guardan estado de negocio. Los que dependen del programa activo (`HomeViewModel`, `HistoryViewModel`, `StudyViewModel`) usan `flatMapLatest` sobre `observeActiveProgram()`, así cambiar de programa reemplaza todos sus datos de una vez.

## 2. Flujos principales

### Arranque y siembra

1. `BaseApplication` lanza `ContentSeeder.ensureSeeded()` en un scope de proceso.
2. Toda lectura de `QuizRepositoryImpl` también llama a `ensureSeeded()` (protegido con `Mutex`), así ninguna pantalla consulta una base a medio cargar.
3. `ContentPackProvider` lee y valida el paquete; con errores, devuelve `null` a todos (seeder, programas y lecciones) y la app se muestra vacía.
4. El seeder compara versión y huella del paquete con las registradas en DataStore (`ContentSync`). Si cambió algo o la base está vacía, sincroniza por id dentro de una transacción y registra la versión y la huella nuevas.

### Cambio de programa

`HomeViewModel.selectProgram(id)` guarda el id en DataStore. `ProgramRepositoryImpl.observeActiveProgram()` combina la lista de programas con ese id: si el id no existe en el paquete (programa retirado), entrega el primero. Todas las pantallas que observan el programa activo se recalculan.

### Simulacro con restauración

`ExamViewModel` guarda en `SavedStateHandle` los ids de las preguntas, las respuestas, las marcas, la posición, la hora límite (reloj monótono) y el id del programa. Si Android cierra el proceso, al volver restaura el examen con ese mismo programa aunque el usuario haya cambiado de programa después, y el tiempo sigue corriendo como en un examen real.

## 3. Persistencia

Room versión 1, archivo `app_estudio.db`. Tres tablas: `questions` (contenido más estadísticas del usuario), `quiz_attempts` y `glossary`. Los programas y las lecciones no se guardan: son contenido estático del APK.

Sincronización de contenido por id:

- ids nuevos: se insertan;
- ids existentes: se actualizan programa, área, enunciado, respuesta, explicación y fuente, **sin tocar** `timesCorrect`, `timesFailed` ni `lastAnsweredAt`;
- ids que ya no están: se eliminan;
- el glosario se reemplaza completo.

### Migraciones

El esquema se exporta a `app/schemas/` y se versiona. Hoy existe solo la versión 1, así que no hay migraciones. La política para el primer cambio: subir `QuizDatabase.VERSION`, exportar el JSON nuevo, agregar su `Migration(N, N+1)` a `QuizDatabase.MIGRATIONS` y un test instrumentado con `MigrationTestHelper` (`room-testing` ya está en las dependencias de `androidTest`). Un downgrade recrea la base.

Las consultas con listas de ids (`getQuestionsByIds`, `deleteQuestionsByIds`) se hacen en lotes de 500 (`ContentSeeder.SQLITE_SAFE_BATCH`): SQLite anterior a 3.32, el de Android 11 o menos, admite 999 parámetros por consulta.

## 4. Decisiones

### ADR-001 — El temario es contenido, no código

**Contexto.** El proyecto nació como app para un examen específico, con áreas, reglas y textos escritos en Kotlin y `strings.xml`. Reutilizarlo para otra materia exigía editar código en decenas de archivos.
**Decisión.** Programas, áreas, reglas de examen, glosario, lecciones y enlaces viven en JSON. El código no conoce ningún temario.
**Consecuencias.** Un mismo código sirve para cualquier materia y se puede publicar sin el banco de preguntas de nadie. A cambio, la app debe tolerar paquetes vacíos, parciales o mal escritos (ADR-007).

### ADR-002 — Ids de pregunta estables

**Decisión.** El `id` de cada pregunta viene del JSON y es la clave primaria.
**Consecuencias.** Corregir un enunciado conserva el progreso de cada persona. Un id retirado no se puede reutilizar, o heredaría las estadísticas de otra pregunta.

### ADR-003 — Simulacro balanceado por área y por respuesta

**Decisión.** `ExamBlueprint.allocate` reparte el examen entre áreas en proporción a su tamaño (método del resto mayor) y `splitByAnswer` toma mitad verdaderas, mitad falsas.
**Alternativa descartada.** Preguntas al azar: con un banco cargado hacia "verdadero", contestar siempre lo mismo aprobaba.

### ADR-004 — Sin internet, verificado por el build

**Decisión.** La tarea `verifyReleaseNoNetworkPermission` lee el manifest final de release y falla si contiene `android.permission.INTERNET`. Está enganchada a `check`.
**Consecuencias.** La garantía no depende de que alguien revise cada dependencia nueva. Los enlaces se abren con un `Intent` hacia el navegador.

### ADR-005 — Tiempo inyectable

**Decisión.** `TimeSource` separa el reloj monótono (temporizadores) del reloj de pared (fechas del historial). Nadie en ViewModels ni dominio llama a `System.currentTimeMillis()`.
**Consecuencias.** Las pruebas avanzan el tiempo virtual: un examen de 60 minutos se prueba en milisegundos.

### ADR-006 — Base de datos nueva en versión 1

**Contexto.** El proyecto anterior llegó a la versión 22 de su esquema, con columnas de modo fijas.
**Decisión.** App Estudio es una app nueva (otro `applicationId`), así que parte en v1 sin migraciones heredadas.
**Consecuencias.** Esquema limpio. La app anterior sigue su propio camino desde su repositorio.

### ADR-007 — Validar el paquete antes de instalarlo

**Decisión.** `ContentValidator` define las reglas una sola vez. `ContentPackTest` las corre con la suite de tests (con el paquete elegido) y `ContentPackProvider` las corre en el teléfono. Con errores, el paquete se descarta entero: ni se instala ni se muestran sus programas.
**Alternativa descartada.** Conservar lo instalado y mostrar los programas del paquete nuevo: mezclaba programas nuevos con preguntas viejas y un id repetido cerraba la app.
**Consecuencias.** Un autor ve el mismo mensaje en su terminal que en Logcat. Un paquete roto deja la app vacía, nunca a medias; el progreso guardado no se borra y vuelve al corregir el paquete.

### ADR-008 — El paquete se elige al compilar

**Alternativa descartada.** Importar archivos desde el teléfono: requiere selector de archivos, manejo de varios paquetes instalados y validación con interfaz de errores.
**Decisión.** Gradle agrega como assets `-Pcontent.dir`, `content/local` o `content/sample`, en ese orden.
**Consecuencias.** Sirve a quien programa; quien no, depende de que alguien compile su app. Es el primer candidato del roadmap.

### ADR-009 — Reglas de arquitectura y seguridad verificadas en tests y build

**Decisión.** Los invariantes críticos se validan de forma automática: `ArchitectureRulesTest` comprueba el aislamiento de `domain/`, que `ui/` no importe `data/local/` y el uso de `TimeSource`; `UrlSafety` (`isAllowedWebUrl`) valida esquemas `http://`/`https://` tanto en `ContentValidator` como antes de abrir un `Intent`; `ThemeContrastTest` valida contraste AA; y `:app:verifyReleaseTag` comprueba que el tag de release coincida con `versionName`.
**Consecuencias.** Los regresos de arquitectura o permisos no dependen de revisión manual en pull requests.

## 5. Dónde cambiar qué

| Quiero... | Dónde |
| --- | --- |
| Agregar un programa, un área o preguntas | El paquete de contenido (`content/local/assets/`), sin tocar código |
| Cambiar cuántas preguntas o minutos tiene un examen | `exam` del programa en `programs.json` |
| Agregar un campo al formato de contenido | `data/content/ContentDtos.kt`, `data/mapper/Mappers.kt`, `content/schema/` y `docs/CONTENT_FORMAT.md` |
| Agregar una regla de validación | `domain/content/ContentValidator.kt` y su test |
| Cambiar nombre, autor, sitio o correo | `gradle.properties` (`brand.*`) |
| Cambiar colores | `ui/theme/Color.kt`; `ThemeContrastTest` comprueba el contraste |
| Agregar una columna a la base | `data/local/QuizDatabase.kt`: subir `VERSION`, escribir la `Migration` y su test |
