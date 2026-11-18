# Arma tu programa de estudio

App Estudio no trae ningún temario escrito en el código. Lo que se estudia sale de un paquete de cuatro archivos JSON que eliges al compilar. Este repositorio incluye uno de muestra en [`sample/`](sample/assets) con dos programas: cultura general y programación.

```
content/
  schema/          JSON Schema de cada archivo
  sample/assets/   paquete de muestra (versionado)
  local/assets/    tu paquete (ignorado por git, se usa automáticamente si existe)
```

## En cinco pasos

1. **Copia la muestra.**
   ```powershell
   Copy-Item -Recurse content\sample content\local
   ```
   Desde ese momento Gradle compila con `content/local` y deja la muestra intacta.

2. **Declara tus programas** en `programs.json`. Un programa es lo que alguien quiere aprobar: un examen, una certificación, un ramo. Fija sus áreas y las reglas del simulacro.
   ```json
   {
     "contentVersion": 1,
     "programs": [
       {
         "id": "licencia-clase-b",
         "title": "Licencia clase B",
         "exam": { "questionCount": 35, "durationMinutes": 45, "passPercent": 80 },
         "modules": [
           { "code": "SENALES", "title": "Señales del tránsito" },
           { "code": "MECANICA", "title": "Mecánica básica" }
         ]
       }
     ]
   }
   ```

3. **Escribe las preguntas** en `questions.json`. Una afirmación por pregunta, la respuesta y por qué.
   ```json
   {
     "questions": [
       {
         "id": 1,
         "program": "licencia-clase-b",
         "module": "SENALES",
         "isTrue": false,
         "text": "Una luz amarilla intermitente obliga a detenerse.",
         "explanation": "Indica precaución: se puede avanzar reduciendo la velocidad.",
         "reference": "Manual del conductor, cap. 3"
       }
     ]
   }
   ```
   Apunta a una mitad de verdaderas: si son más del 65 %, contestar siempre «Verdadero» empieza a dar puntaje.

4. **Valida** antes de instalar. Corre las mismas reglas que la app aplica al arrancar e imprime cada error con el id que lo causa. Un paquete con errores no se instala: la app abre vacía hasta que lo corrijas.
   ```powershell
   .\gradlew.bat :app:testDebugUnitTest --tests "*ContentPackTest*"
   ```

5. **Compila e instala.**
   ```powershell
   .\gradlew.bat :app:installDebug
   ```

El glosario (`glossary.json`) y las lecciones (`lessons.json`) son opcionales: si un programa no trae lecciones o enlaces, sus accesos no aparecen.

## Antes de publicar una actualización

- Sube `contentVersion` en `programs.json`. La app detecta igual un cambio de contenido, pero la versión te dice qué tiene instalado cada persona.
- No cambies el `id` de una pregunta existente ni reutilices el de una retirada: el progreso de cada persona está guardado por id.
- Para compilar con un paquete que vive en otra carpeta: `.\gradlew.bat "-Pcontent.dir=ruta\al\paquete" :app:assembleRelease`.

Referencia completa de campos y reglas: [`docs/CONTENT_FORMAT.md`](../docs/CONTENT_FORMAT.md).
