# Marca, nombre y contenido

La licencia Apache 2.0 cubre el **código**. No cubre la identidad del proyecto: la sección 6 de la licencia excluye de forma expresa el uso de nombres comerciales y marcas.

## Lo que no está licenciado

| Elemento | Dónde aparece |
| --- | --- |
| El nombre **App Estudio** | `gradle.properties` (`brand.appName`) |
| El logo **d1** | `app/src/main/res/drawable/ic_launcher_*`, `ic_brand_d1.xml`, `app/src/main/res/mipmap-*`, `docs/assets/logo-d1.svg` |
| La identidad **dur1al** (autoría, firma y enlaces) | `gradle.properties` (`brand.*`), `NOTICE` |
| El identificador de aplicación `com.dur1al.appestudio` | `app/build.gradle.kts` |

El paquete demo de `content/sample/` se distribuye con el código bajo Apache 2.0: úsalo como plantilla. Los paquetes de contenido de cada autor son de su autor y no forman parte de este repositorio.

## Si publicas un fork

Antes de distribuir una compilación propia, en cualquier tienda o canal:

1. Cambia `applicationId` y `namespace` en `app/build.gradle.kts`.
2. Reemplaza los valores `brand.*` de `gradle.properties` (nombre, autor, sitio, correo).
3. Reemplaza el logo: los drawables `ic_launcher_*` e `ic_brand_d1`, y los íconos de `mipmap-*`.
4. Conserva el archivo `NOTICE`, como exige la licencia. Puedes agregarle tu propia atribución.
5. Usa tu propio contenido (ver `docs/CONTENT_FORMAT.md`).

Puedes usar el código para estudiar, como base de otro proyecto o para contribuir aquí, sin pedir permiso. Lo que no puedes hacer es presentar tu fork como la app original.
