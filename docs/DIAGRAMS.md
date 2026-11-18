# Diagramas del sistema — App Estudio (v1.0.0)

Cada diagrama usa los nombres reales de clases y métodos del código. Si cambias alguno, actualiza el diagrama en el mismo cambio.

## 1. Contexto: quién hace qué

```mermaid
flowchart LR
    Autor["Autor del contenido<br/>(escribe JSON)"] -->|programs, questions,<br/>glossary, lessons| Paquete[("Paquete<br/>content/local/assets")]
    Paquete -->|"Gradle: assets del APK"| App["App Estudio"]
    CI["ContentPackTest<br/>(al compilar)"] -.valida.-> Paquete
    Estudiante["Estudiante"] -->|practica, rinde,<br/>repasa| App
    App -->|progreso| Local[("Room + DataStore<br/>en el teléfono")]
    App -->|Intent| Navegador["Navegador del sistema<br/>(enlaces)"]
```

## 2. Paquetes y regla de dependencias

```mermaid
flowchart TB
    subgraph ui
        screens --> viewmodel
        screens --> components
        screens --> theme
    end
    subgraph domain
        model
        content["content (ContentValidator)"]
        repository["repository (contratos)"]
    end
    subgraph data
        dcontent["content (ContentSource, ContentPackLoader)"]
        local["local (QuizDatabase, ContentSeeder)"]
        drepo["repository (*Impl)"]
        mapper
    end
    viewmodel --> repository
    viewmodel --> model
    drepo -.implementa.-> repository
    drepo --> local
    drepo --> dcontent
    local --> content
    dcontent --> mapper --> model
    di["di (Hilt)"] --> drepo
```

`domain` no importa nada de `ui`, `data`, `android.*` ni `androidx.*`.

## 3. Contratos e implementaciones

```mermaid
classDiagram
    class ProgramRepository {
        <<interface>>
        +observePrograms() Flow~List~StudyProgram~~
        +observeActiveProgram() Flow~StudyProgram?~
        +setActiveProgram(id)
    }
    class QuizRepository {
        <<interface>>
        +getExamQuestions(count, programId) List~Question~
        +getQuestionsByModule(count, programId, moduleCode) List~Question~
        +getReviewQuestions(count, programId) List~Question~
        +insertAttempt(score, total, label, programId)
        +observeModuleStats(programId) Flow~List~ModuleStat~~
    }
    class LessonRepository {
        <<interface>>
        +getLessons(programId) LessonBook
    }
    class ProgramRepositoryImpl
    class QuizRepositoryImpl
    class LessonRepositoryImpl
    class ContentPackLoader {
        +load() ContentPack?
    }
    class ContentPackProvider {
        +validPack() ContentPack?
    }
    class ContentSeeder {
        +ensureSeeded()
    }
    class ContentValidator {
        <<object>>
        +validate(pack) List~ContentIssue~
    }
    ProgramRepository <|.. ProgramRepositoryImpl
    QuizRepository <|.. QuizRepositoryImpl
    LessonRepository <|.. LessonRepositoryImpl
    ProgramRepositoryImpl --> ContentPackProvider
    LessonRepositoryImpl --> ContentPackProvider
    QuizRepositoryImpl --> ContentSeeder
    ContentSeeder --> ContentPackProvider
    ContentPackProvider --> ContentPackLoader
    ContentPackProvider --> ContentValidator
```

## 4. Modelo de dominio

```mermaid
classDiagram
    class StudyProgram {
        id
        title
        description
        exam: ExamConfig
        modules: List~StudyModule~
        links: List~ProgramLink~
    }
    class ExamConfig {
        questionCount
        durationMinutes
        passPercent
        passRatio()
        durationMillis()
    }
    class StudyModule {
        code
        title
    }
    class Question {
        id
        program
        module
        text
        isTrue
        explanation
        reference
        timesCorrect
        timesFailed
    }
    class ContentPack {
        contentVersion
        programs
        questions
        glossary
    }
    StudyProgram *-- ExamConfig
    StudyProgram *-- StudyModule
    ContentPack o-- StudyProgram
    ContentPack o-- Question
    Question ..> StudyProgram : program = id
    Question ..> StudyModule : module = code
```

## 5. Base de datos (Room v1)

```mermaid
erDiagram
    questions {
        int id PK
        string program
        string module
        string text
        bool isTrue
        string explanation
        string reference
        int timesCorrect
        int timesFailed
        long lastAnsweredAt
    }
    quiz_attempts {
        int id PK
        long date
        int score
        int totalQuestions
        string label
        string program
    }
    glossary {
        string term PK
        string definition
        string category
        string program
    }
```

Las tablas se relacionan con los programas por el texto `program`, no por clave foránea: los programas no están en la base.

## 6. Navegación

```mermaid
flowchart LR
    Home["Inicio"] --> Quiz["Práctica"]
    Home --> Exam["Simulacro"]
    Home --> Settings["Ajustes"]
    Home --- Study["Estudiar"]
    Home --- History["Progreso"]
    Study --> Exam
    Study --> Survival["Supervivencia"]
    Study --> Flashcards["Tarjetas"]
    Study --> Glossary["Glosario"]
    Study --> Lessons["Lecciones*"]
    Study --> Links["Enlaces*"]
    Study -->|área| Quiz
    History -->|área / repaso| Quiz
    Exam -->|área reprobada| Quiz
```

Inicio, Estudiar y Progreso son pestañas. \*Solo aparecen si el programa activo trae lecciones o enlaces.

## 7. Arranque y siembra del contenido

```mermaid
sequenceDiagram
    participant App as BaseApplication
    participant S as ContentSeeder
    participant P as ContentPackProvider
    participant L as ContentPackLoader
    participant V as ContentValidator
    participant DS as DataStoreManager
    participant DB as QuizDatabase

    App->>S: ensureSeeded() (scope de proceso)
    S->>P: validPack()
    P->>L: load() (una vez por proceso)
    alt sin programs.json o questions.json
        L-->>P: null
        P-->>S: null
        S-->>App: nada que instalar (estados vacíos)
    else paquete leído
        L-->>P: ContentPack
        P->>V: validate(pack)
        alt con errores
            P-->>S: null (Log.e por error; tampoco se muestran sus programas)
            S-->>App: base sin cambios, app vacía
        else válido
            P-->>S: ContentPack
            S->>DS: versión y huella instaladas
            alt ContentSync.needsSync = false
                S-->>App: ya está al día
            else versión mayor, huella distinta o base vacía
                S->>DB: transacción: insertar nuevas, actualizar sin tocar estadísticas, borrar retiradas en lotes, reemplazar glosario
                S->>DS: setInstalledContent(versión, huella)
            end
        end
    end
```

## 8. Práctica de un área

```mermaid
sequenceDiagram
    actor E as Estudiante
    participant St as StudyScreen
    participant VM as QuizViewModel
    participant P as ProgramRepository
    participant Q as QuizRepository

    E->>St: toca el área "Kotlin"
    St->>VM: Screen.Quiz(15, MODULE, "KOTLIN")
    VM->>P: observeActiveProgram().first()
    VM->>Q: getQuestionsByModule(15, programId, "KOTLIN")
    Note over Q: filtra por programa y área:<br/>el mismo código en otro programa no se mezcla
    Q-->>VM: preguntas, mitad V y mitad F si alcanza
    loop cada respuesta
        E->>VM: submitAnswer(true/false)
        VM->>Q: recordAnswer(id, correcta)
    end
    VM->>Q: insertAttempt(score, total, "Área · Kotlin", programId)
```

## 9. Qué paquete se compila

```mermaid
flowchart TD
    A{"¿-Pcontent.dir?"} -->|sí| D1["usa esa carpeta"]
    A -->|no| B{"¿existe content/local/assets?"}
    B -->|sí| D2["usa content/local"]
    B -->|no| D3["usa content/sample (demo)"]
    D1 & D2 & D3 --> C{"¿la carpeta tiene assets/?"}
    C -->|sí| OK["assets del APK + content.assets.dir para ContentPackTest"]
    C -->|no| EMPTY["compila sin contenido;<br/>ContentPackTest se omite"]
```
