# Ficha de Google Play — versión 1.4.0

Textos listos para pegar en Play Console. La app es un simulador de estudio **no oficial**:
no usar "oficial", "certificado por" ni logos de Carabineros o de la SPD (política de
suplantación y afirmaciones engañosas de Google Play).

## Notas de la versión (máx. 500 caracteres)

```
Novedades:
• 544 preguntas V/F con explicación y base legal, actualizadas a la Ley 21.659.
• Simulacro de examen repartido por áreas, con aviso de tiempo y revisión al entregar.
• Nuevo "Repasar mis errores": practica lo que más fallas.
• Rendimiento por área para saber qué estudiar.
• Flashcards con "Lo sabía / No lo sabía".
• Tema claro opcional y mejor accesibilidad.
• Tu historial se conserva al actualizar.
```

## Descripción corta (máx. 80 caracteres)

```
Prepara el examen OS-10 y CCTV: 544 preguntas, simulacros y repaso de errores.
```

## Descripción completa

```
Prepárate para el examen de guardia de seguridad OS-10 y para operación de CCTV con un simulador gratuito y sin publicidad.

SIMULACRO DE EXAMEN
• 60 preguntas en 60 minutos (OS-10) o 40 en 45 minutos (CCTV).
• Preguntas repartidas entre todas las áreas del temario, mitad verdaderas y mitad falsas.
• Marca preguntas dudosas, revisa el mapa del examen y entrega cuando estés listo.
• Resultado con nota, desglose por área y revisión de cada respuesta.

ESTUDIA LO QUE TE FALTA
• Repasar mis errores: vuelven las preguntas que fallas hasta que las domines.
• Rendimiento por área: legislación, protección de instalaciones, emergencias, primeros auxilios, prevención de riesgos, ética y comunicaciones.
• Práctica rápida con corrección inmediata, explicación y referencia legal.

MÁS HERRAMIENTAS
• Flashcards, modo Supervivencia y glosario con búsqueda.
• Manual de CCTV: cámaras, grabadores, redes, privacidad y cadena de custodia.
• Acceso directo al portal de seguridad privada de la SPD.
• Tema oscuro o claro.

CONTENIDO ACTUALIZADO
Más de 500 preguntas con explicación y base legal, revisadas según la Ley 21.659 sobre Seguridad Privada.

AVISO
Aplicación de estudio NO OFICIAL, sin relación con Carabineros de Chile ni con la Subsecretaría de Prevención del Delito. Verifica siempre la información con las fuentes oficiales.
```

## Antes de publicar

- [x] Revisar las preguntas legales contra el texto vigente de la Ley 21.659 y el D.S. N° 209 (hecho; cada una cita su artículo).
- [x] Confirmar `versionCode`/`versionName` en `app/build.gradle.kts`: 6 / 1.4.0.
- [ ] Generar el AAB firmado: `./gradlew :app:bundleRelease` (requiere `keystore.properties`).
- [ ] Probar con TalkBack en un teléfono físico (en el emulador no se pudo).
- [ ] Actualizar capturas: los títulos cambiaron ("Simulacro de examen", "Repasar mis errores", pestaña "Áreas").
