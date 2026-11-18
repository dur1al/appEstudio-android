# Ejemplo: OS-10 y CCTV

Es el banco con el que nació esta app, cuando solo servía para preparar el curso de guardia de seguridad (OS-10) y el de operador CCTV en Chile. Lo dejo como ejemplo de un paquete real y completo.

| Programa | Preguntas | Áreas | Simulacro |
| :--- | ---: | :--- | :--- |
| Guardia de seguridad OS-10 | 434 | 7 | 60 preguntas, 60 min, aprueba con 60 % |
| Operador CCTV | 110 | 1 | 40 preguntas, 45 min, aprueba con 60 % |

En total son 544 preguntas, 55 términos de glosario y 6 lecciones de CCTV con su autoevaluación.

## Compilarlo

```powershell
.\gradlew.bat "-Pcontent.dir=content/examples/os10-cctv" :app:assembleDebug
```

## Antes de confiar en él

- Es material de estudio hecho por una persona, no un documento oficial ni afiliado a Carabineros, a la Subsecretaría de Prevención del Delito ni a ningún organismo.
- La normativa cambia. Las referencias (`reference`) apuntan a la Ley 21.659 y a su reglamento tal como los entendí al escribirlas; contrástalas con el texto vigente.
- Si encuentras un error, abre un issue con el `id` de la pregunta.
