# Formato del paquete de contenido

Un paquete son hasta cuatro archivos JSON dentro de una carpeta `assets/`. La guía rápida para armar uno está en [`content/README.md`](../content/README.md); este documento es la referencia completa.

```
<paquete>/assets/
  programs.json    obligatorio   -> content/schema/programs.schema.json
  questions.json   obligatorio   -> content/schema/questions.schema.json
  glossary.json    opcional      -> content/schema/glossary.schema.json
  lessons.json     opcional      -> content/schema/lessons.schema.json
```

Gradle usa `-Pcontent.dir=<carpeta>`, si no `content/local/` y, si no, `content/sample/`. Los campos que el código no conoce se ignoran, así un paquete puede llevar notas propias.

## programs.json

```json
{
  "schemaVersion": 1,
  "contentVersion": 3,
  "programs": [
    {
      "id": "redes-ccna",
      "title": "Redes CCNA",
      "description": "Fundamentos de redes para la certificación.",
      "exam": { "questionCount": 50, "durationMinutes": 60, "passPercent": 80 },
      "modules": [
        { "code": "OSI", "title": "Modelo OSI" },
        { "code": "IPV4", "title": "Direccionamiento IPv4" }
      ],
      "links": [
        { "title": "RFC 791", "url": "https://www.rfc-editor.org/rfc/rfc791", "description": "Protocolo IP" }
      ]
    }
  ]
}
```

| Campo | Obligatorio | Regla |
| --- | --- | --- |
| `schemaVersion` | no (1) | Versión del formato. Hoy solo existe `1`. |
| `contentVersion` | sí | Entero que **subes en cada publicación**. Vale para los cuatro archivos. La app también detecta un cambio de contenido con la misma versión (compara una huella), pero subirla deja constancia de qué publicaste. |
| `programs[].id` | sí | Único y estable: preguntas, glosario, lecciones e historial lo referencian. Minúsculas, números y guiones. |
| `programs[].title` | sí | Lo que se ve en el selector y en los encabezados. |
| `programs[].description` | no | Una línea bajo el título en Inicio. |
| `programs[].exam` | no | `questionCount` (40), `durationMinutes` (45), `passPercent` (60). El porcentaje también decide qué área está aprobada. |
| `programs[].modules` | sí, al menos una | `code` (mayúsculas, números y `_`) y `title`. El orden es el que se muestra. |
| `programs[].links` | no | `title` y `url` (`http://` o `https://`, sin repetir). Se abren en el navegador. Sin enlaces, la sección no aparece. |

## questions.json

```json
{
  "questions": [
    {
      "id": 101,
      "program": "redes-ccna",
      "module": "IPV4",
      "isTrue": false,
      "text": "Una dirección /24 permite 256 equipos.",
      "explanation": "Permite 254: la primera es la dirección de red y la última la de difusión.",
      "reference": "RFC 919"
    }
  ]
}
```

| Campo | Obligatorio | Regla |
| --- | --- | --- |
| `id` | sí | Entero positivo, único en **todo** el paquete y estable. El progreso de cada persona se guarda por id. Nunca reutilices el de una pregunta retirada. |
| `program` | sí | `id` de un programa de `programs.json`. |
| `module` | sí | `code` de un área de ese programa. Dos programas pueden usar el mismo código sin mezclarse. |
| `isTrue` | sí | Respuesta correcta. |
| `text` | sí | Una sola afirmación, que se pueda calificar sin ambigüedad. |
| `explanation` | sí | Por qué es verdadera o falsa. Se muestra tras responder; no empieces con «Falso». |
| `reference` | no | Fuente: artículo de ley, capítulo, documentación. Se muestra bajo la explicación. |
| `needsReview` | no | Marca de trabajo del autor. La app la ignora. |

## glossary.json

Un arreglo. Se reemplaza completo en cada sincronización.

```json
[
  { "term": "Máscara de subred", "definition": "Indica qué parte de la dirección identifica la red.", "category": "IPv4", "program": "redes-ccna" },
  { "term": "Recuerdo activo", "definition": "Intentar recordar antes de mirar la respuesta.", "category": "Cómo estudiar" }
]
```

| Campo | Obligatorio | Regla |
| --- | --- | --- |
| `term` | sí | Único en todo el paquete. |
| `definition` | sí | |
| `category` | sí | Texto libre; agrupa los términos en filtros. |
| `program` | no | Sin este campo, el término aparece en todos los programas. |

## lessons.json

Lecturas breves y una autoevaluación. No se guardan en la base ni cuentan para el historial. Si un programa no tiene lecciones, su acceso no aparece.

```json
{
  "lessons": [
    {
      "id": 1, "program": "redes-ccna", "title": "Subredes en cinco minutos", "category": "IPv4",
      "summary": "Cómo leer una máscara sin calculadora.",
      "content": "Primer punto.\nSegundo punto.",
      "keyTips": ["La máscara /24 deja 8 bits para equipos."]
    }
  ],
  "quiz": [
    { "id": 1, "program": "redes-ccna", "text": "Un /30 sirve para un enlace punto a punto.", "isTrue": true, "explanation": "Deja exactamente dos direcciones utilizables." }
  ]
}
```

`category` es texto libre y los filtros aparecen en el orden en que se leen. Cada salto de línea de `content` es un punto aparte.

## Reglas de validación

`ContentValidator` aplica las mismas reglas en dos lugares: en `ContentPackTest`, que corre con la suite de tests (no con `assemble` ni `installDebug`), y en el teléfono al abrir la app. Con un solo error, **el paquete entero se descarta**: la app se muestra sin contenido hasta corregirlo. Así nunca quedan programas nuevos sobre preguntas viejas.

| Regla | Severidad |
| --- | --- |
| `id` de programa repetido, programa sin `id` o sin `title` | Error |
| Programa sin áreas, `code` de área repetido, área sin `code` o sin `title` | Error |
| `exam.questionCount` o `exam.durationMinutes` menores que 1; `exam.passPercent` fuera de 1 a 100 | Error |
| Enlace repetido en un programa, o que no empieza con `http://` o `https://` | Error |
| `id` de pregunta repetido o no positivo | Error |
| Pregunta de un programa que no existe, o con un área que su programa no declara | Error |
| Enunciado o explicación en blanco | Error |
| Término de glosario repetido | Error |
| `id` de lección o de autoevaluación repetido dentro de un programa; lecciones de un programa que no existe | Error |
| Menos preguntas que `exam.questionCount` | Advertencia: el simulacro usa las que hay e Inicio muestra «Banco parcial» |
| 65 % o más de verdaderas en un programa | Advertencia |
| Programa sin preguntas | Advertencia: sus modos quedan vacíos |

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*ContentPackTest*"
```

Imprime cada advertencia y falla con la lista de errores. Corre este comando antes de cada `installDebug` o `bundleRelease`.

## Archivos ausentes o dañados

| Situación | Comportamiento |
| --- | --- |
| Falta `programs.json` o `questions.json` | La app abre en estado vacío con instrucciones para agregar contenido |
| Falta `glossary.json` | Glosario vacío |
| Falta `lessons.json` | Sin acceso a Lecciones |
| Un archivo con JSON inválido | Se registra en Logcat (`ContentSource`) y se trata como ausente |
| Paquete con errores de validación | Se registra cada error en Logcat (etiqueta `ContentPack`) y la app se muestra sin contenido; el progreso guardado no se borra |

## Publicar una actualización sin borrar el progreso

Cuando sube `contentVersion` o cambia el contenido, la app sincroniza las preguntas por `id`:

- ids nuevos: se insertan;
- ids existentes: se actualiza su contenido y se **conservan** aciertos, fallos y fecha de última respuesta;
- ids que ya no están: se eliminan.

Para la sincronización basta con que el contenido cambie, pero sube igual `contentVersion` en cada publicación: es tu registro de qué versión tiene cada persona.

## Validar en el editor

Los esquemas sirven para autocompletar y marcar errores mientras escribes. En VS Code, `.vscode/settings.json`:

```json
"json.schemas": [
  { "fileMatch": ["**/assets/programs.json"], "url": "./content/schema/programs.schema.json" },
  { "fileMatch": ["**/assets/questions.json"], "url": "./content/schema/questions.schema.json" },
  { "fileMatch": ["**/assets/glossary.json"], "url": "./content/schema/glossary.schema.json" },
  { "fileMatch": ["**/assets/lessons.json"], "url": "./content/schema/lessons.schema.json" }
]
```
