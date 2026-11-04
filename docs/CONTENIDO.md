# Banco de preguntas y glosario

El contenido vive en `app/src/main/assets/`:

- `questions.json`: `{ "contentVersion": N, "questions": [...] }`
- `glossary.json`: lista de `{ term, definition, category }`

Al iniciar, `ContentSeeder` compara `contentVersion` con la versión instalada en el teléfono y,
si es mayor, sincroniza **por id**: inserta las nuevas, actualiza el texto de las existentes
sin tocar las estadísticas del usuario y borra las que ya no están. El historial se conserva.

## Formato de una pregunta

```json
{
  "id": 460,
  "module": "PRIMEROS_AUXILIOS",
  "isTrue": false,
  "text": "Enunciado afirmativo, sin signos de pregunta.",
  "explanation": "Por qué es verdadera o falsa, en una o dos frases.",
  "legalReference": "Ley N° 21.659, art. X",
  "needsReview": true
}
```

| Campo | Regla |
|---|---|
| `id` | Único y **nunca reutilizado**. Las nuevas siguen al mayor id existente. Las estadísticas del usuario cuelgan del id. |
| `module` | Uno de: `LEGISLACION`, `PROTECCION`, `EMERGENCIAS`, `PRIMEROS_AUXILIOS`, `PREVENCION_RIESGOS`, `ETICA`, `COMUNICACIONES`, `CCTV` (enum `StudyModule`). |
| `explanation` | No empezar con "VERDADERO." ni "FALSO.": la app ya muestra si acertaste. |
| `needsReview` | Opcional. Marca plazos, montos, edades o artículos que hay que verificar con el texto oficial antes de publicar. La app lo ignora. |

## Publicar contenido nuevo

1. Agregar o editar preguntas. Para corregir una pregunta, editarla conservando su id. Para
   reemplazarla por otra distinta, borrarla y crear una nueva con id nuevo.
2. Subir `contentVersion` en 1.
3. Ejecutar `./gradlew :app:testDebugUnitTest --tests "*QuestionBankTest"`. Verifica ids y
   enunciados únicos, módulos válidos, explicaciones presentes, cantidad mínima por área y
   para un examen completo, y que no haya demasiadas verdaderas.
4. Revisar las preguntas con `needsReview: true`.

## Criterios de calidad

- Mantener verdaderas y falsas cerca del 50/50. Si la mayoría fueran verdaderas, responder
  siempre "Verdadero" bastaría para aprobar sin estudiar.
- Una idea por pregunta. Evitar dobles negaciones y palabras absolutas ("siempre", "nunca")
  que delaten la respuesta.
- Antes de agregar una pregunta, buscar si ya existe otra que pregunte lo mismo.
- El examen reparte las preguntas entre áreas en proporción a su tamaño (`ExamBlueprint`).
  Un área con muchas más preguntas tendrá más peso en el examen.
