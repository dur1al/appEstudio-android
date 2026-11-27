# Seguridad

## Superficie de ataque

La app no tiene backend, cuentas ni permiso de internet; el build lo verifica con `.\gradlew.bat :app:verifyNoInternetPermission`. El progreso vive en el dispositivo (Room y DataStore) y solo sale de él por el respaldo nativo de Android, si la persona lo tiene activo.

Los puntos donde puede aparecer un problema:

- **Paquetes de contenido**: JSON escrito por terceros que entra al APK. Se decodifica de forma tolerante (`ContentSource`) y se valida antes de instalarse (`ContentValidator`).
- **Enlaces de los programas**: URL definidas en el contenido que se abren con un `Intent` hacia el navegador. Se validan tanto al comprobar el paquete (`ContentValidator`) como en tiempo de ejecución (`isAllowedWebUrl` en `LinksScreen` y `BrandSignature`), aceptando únicamente `http://` o `https://` sin espacios ni caracteres de control.
- **Intents salientes**: navegador, correo y Google Play.
- **Reglas de respaldo**: `app/src/main/res/xml/backup_rules.xml` y `data_extraction_rules.xml`.
- **Firma y CI**: `keystore.properties`, variables `SIGNING_*` y los workflows de `.github/`.

## Cómo reportar

No abras un issue público para una vulnerabilidad. Usa la opción **Report a vulnerability** de la pestaña Security del repositorio, o escribe a la dirección configurada en `brand.supportEmail` (`gradle.properties`), con:

1. una descripción del problema y su impacto;
2. los pasos para reproducirlo (versión de la app y de Android);
3. si la tienes, una propuesta de corrección.

Recibirás respuesta en un plazo de 7 días. Cuando la corrección esté publicada, el reporte se reconoce en `CHANGELOG.md`, salvo que prefieras quedar en el anonimato.

## Versiones con soporte

Solo la última versión publicada recibe correcciones.
