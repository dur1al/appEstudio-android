# Test OS-10 & CCTV Chile

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84.svg?style=flat&logo=android)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF.svg?style=flat&logo=kotlin)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material%203-4285F4.svg?style=flat)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Author](https://img.shields.io/badge/Author-dur1al-8B77D6.svg)](https://seguridad.dur1al.cl)

Aplicación Android moderna y gratuita de preparación y estudio para las acreditaciones de **Guardia de Seguridad Privada OS-10** y **Operador de CCTV** en Chile, actualizada conforme a la **Ley N° 21.659** de Seguridad Privada.

Desarrollada de forma independiente por **[dur1al](https://seguridad.dur1al.cl)**.

---

## Características Principales

* **Simulacro de Examen Oficial:** Evaluaciones con temporizador (60 preguntas en 60 minutos para OS-10; 40 preguntas en 45 minutos para CCTV), distribuidas equitativamente según el temario y con balance 50/50 de enunciados verdaderos y falsos.
* **Banco de Preguntas Exhaustivo:** Más de 500 preguntas con justificación técnica, explicación inmediata y cita directa del articulado de la Ley 21.659.
* **Repaso Inteligente de Errores:** Algoritmo de persistencia local que prioriza las preguntas con menor porcentaje de aciertos históricos.
* **Módulo Técnico de CCTV y Redes:** Cobertura de cámaras analógicas e IP, NVR/DVR, resoluciones, compresión H.264/H.265 y protocolos legales de custodia de grabaciones.
* **Herramientas de Memorización:** Modo Supervivencia (desafío por rachas sin límite) y Flashcards con autoevaluación.
* **Glosario y Accesos Directos:** Términos técnicos con búsqueda en tiempo real e información sobre el portal digital de la Subsecretaría de Prevención del Delito (SPD).
* **Privacidad Total y Modo Offline:** Toda la información, progreso y base de datos residen 100% de manera local en el dispositivo del usuario (Room DB y DataStore). Sin publicidad, rastreadores ni registro de cuentas.

---

## Arquitectura y Stack Tecnológico

El proyecto sigue las directrices recomendadas por Google de arquitectura limpia (*Clean Architecture*) y programación reactiva:

* **Lenguaje:** Kotlin 2.0+
* **Interfaz de Usuario:** Jetpack Compose + Material Design 3 con soporte completo para Tema Oscuro/Claro y diseño responsivo.
* **Inyección de Dependencias:** Dagger Hilt con scoping modular (`@Singleton`, `@ViewModelScoped`).
* **Persistencia Local:**
  * Room 2.8+ con migraciones versionadas y procesamiento vía KSP2.
  * Jetpack DataStore (Preferences) para ajustes y preferencias de usuario.
* **Concurrencia:** Kotlin Coroutines + StateFlow / SharedFlow.
* **Serialización:** `kotlinx.serialization` para el parseo seguro y eficiente del banco de preguntas y glosario JSON.

---

## Compilación y Ejecución

### Prerrequisitos
* **JDK:** Java 17 o Java 21 (incluido en Android Studio JBR).
* **Android SDK:** Compile SDK 36, Min SDK 24 (Android 7.0+).
* **Gradle:** Gradle Wrapper configurado (8.x / 9.x compatible).

### Clonar el repositorio
```bash
git clone https://github.com/dur1al/Test-OS10-CCTV.git
cd Test-OS10-CCTV
```

### Ejecutar pruebas unitarias
```bash
./gradlew testDebugUnitTest
```

### Compilar APK en modo Debug
```bash
./gradlew assembleDebug
```
El archivo resultante se generará en `app/build/outputs/apk/debug/app-debug.apk`.

### Configuración para Builds de Release (Firma)
Por motivos de seguridad, las credenciales de firma no están versionadas. Para generar un App Bundle (`.aab`) o APK firmado:
1. Copia la plantilla `keystore.properties.template` como `keystore.properties` en la raíz del proyecto.
2. Completa los valores de tu almacén de claves (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`).
3. Ejecuta:
   ```bash
   ./gradlew :app:bundleRelease
   ```

---

## Estructura del Proyecto

```text
Test-OS10-CCTV/
├── app/
│   ├── schemas/                     # Esquemas de base de datos Room versionados
│   └── src/
│       ├── main/
│       │   ├── assets/              # Banco de preguntas (questions.json) y glosario
│       │   ├── java/com/dur1al/os10test/
│       │   │   ├── data/            # Entidades Room, DAOs y repositorios
│       │   │   ├── di/              # Módulos de inyección Hilt
│       │   │   ├── domain/          # Modelos de dominio y lógica de negocio
│       │   │   ├── ui/              # Pantallas Compose, componentes y ViewModels
│       │   │   └── util/            # DataStore, helpers y utilidades de tiempo
│       │   └── res/                 # Recursos gráficos, temas y strings
│       └── test/                    # Suite de pruebas unitarias de lógica y contenido
├── docs/                            # Documentación técnica de contenido y Play Store
├── gradle/                          # Configuración de dependencias (libs.versions.toml)
├── generate_play_store_assets.py    # Script generador de capturas y assets
├── keystore.properties.template     # Plantilla de configuración de firma
└── LICENSE                          # Licencia de código abierto
```

---

## Descargo de Responsabilidad (Legal Disclaimer)

> Esta aplicación es un simulador pedagógico y de estudio **NO OFICIAL**, de carácter gratuito y educativo. No posee afiliación, patrocinio ni certificación formal por parte de Carabineros de Chile (Prefectura de Seguridad Privada OS-10) ni de la Subsecretaría de Prevención del Delito (SPD). Se recomienda a los aspirantes verificar siempre las directivas y reglamentos vigentes en los canales y portales oficiales del Estado de Chile.

---

## Contacto y Autoría

* **Desarrollador:** dur1al
* **Sitio Web Oficial:** [seguridad.dur1al.cl](https://seguridad.dur1al.cl)
* **Correo de Soporte y Sugerencias:** [dur1al.dev@gmail.com](mailto:dur1al.dev@gmail.com)

---

## Licencia

Este proyecto está bajo la Licencia **Apache 2.0**. Para más información, consulta el archivo [LICENSE](LICENSE).
