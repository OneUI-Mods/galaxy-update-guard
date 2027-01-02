# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [**Español**](README.es.md)

Galaxy Update Guard utiliza acceso root para pausar los servicios de actualización del sistema operativo en Samsung Galaxy y restaurar su estado anterior. No afecta a las actualizaciones del sistema de Google Play ni a las actualizaciones de aplicaciones.

Forma parte de [OneUI Mods](https://github.com/OneUI-Mods) y no es una aplicación oficial de Samsung.

## Requisitos

- La instalación requiere Android 17 (API 37) o posterior (`minSdk 37` / `targetSdk 37`).
- Solo se pueden pausar los servicios de actualización en dispositivos Samsung Galaxy con Android 17 (API 37) que tengan instalados ambos servicios de actualización del sistema de Samsung como aplicaciones del sistema.
- Úsala desde la cuenta de usuario principal del dispositivo. Se requiere **acceso root** para pausar y restaurar los servicios; no necesita Xposed ni Vector.

## Instalación y uso

1. Instala el APK de lanzamiento firmado desde [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) o [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases).
2. En la pestaña **Actualizaciones del sistema**, activa **Bloquear actualizaciones del sistema** y concede permiso en tu gestor root. La app guarda el estado actual de cada servicio antes de detenerlos.
3. Toca **Actualizar estado** y comprueba que ambos servicios muestren **Desactivado**.
4. Para quitar el bloqueo, desactiva **Bloquear actualizaciones del sistema**. Se restaurará el estado guardado anteriormente, por lo que los servicios que ya hubieras desactivado por otro método seguirán desactivados.

## Restauración y limitaciones

> **Restaura siempre el estado anterior de los servicios antes de desinstalar la aplicación o borrar sus datos.** El bloqueo continúa activo incluso si caduca el acceso root temporal; necesitarás acceso root nuevamente para levantarlo.

- Si una versión anterior pausó solo uno de los servicios, toca **Restaurar estado anterior** para restaurar el servicio registrado.
- Si aparece “La restauración no se completó”, concede acceso root y toca **Restaurar estado anterior** en la pestaña **Actualizaciones del sistema** para volver a intentarlo.
- No puede interrumpir una actualización cuya instalación ya haya comenzado.
- No cubre variantes de operador que usen otros servicios de actualización, dispositivos gestionados ni actualizaciones realizadas por USB o modo recuperación.

## Interfaz y ajustes

La aplicación utiliza Material 3 en toda su interfaz, organizada en dos pestañas:

- **Actualizaciones del sistema** — muestra el estado y la versión de cada servicio, permite actualizar el estado y seguir las indicaciones de restauración; los errores de la última operación se conservan incluso tras las actualizaciones automáticas al reanudar la pantalla.
- **Información** — incluye un selector de idioma integrado para elegir **Predeterminado del sistema** o cualquiera de los 10 idiomas compatibles.
  - Activa **Material You (Color dinámico)** para adaptar los colores del tema a tu fondo de pantalla en dispositivos compatibles; si está desactivado o no es compatible, se usa el tema azul estándar.
  - Abre **Licencias de código abierto** para buscar, leer y copiar el texto completo de las licencias de la app y sus bibliotecas a pantalla completa.

## Idiomas compatibles

La aplicación es compatible con los siguientes 10 idiomas:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

Puedes cambiar el idioma desde el **selector de idioma integrado** en la pestaña **Información** (todos los 10 idiomas + Predeterminado del sistema) o desde **Ajustes → Aplicaciones → Idiomas de las aplicaciones** en Android 13 y posteriores (`android:localeConfig`).

## Privacidad y seguridad

- No se conecta a internet ni envía datos de análisis. No ejecuta servicios persistentes en segundo plano ni sondeos periódicos.
- Solo cambia el estado activado/desactivado de los dos servicios de actualización objetivo, sin modificar el sistema operativo, los archivos de actualización ni los ajustes de red.

## Desarrollo, informes de errores y licencia

Para mantener reducido el tamaño del APK de lanzamiento, la compilación reduce código con R8, elimina recursos sin usar e incluye únicamente las traducciones de los 10 idiomas compatibles. Usa Kotlin y AndroidX y no empaqueta bibliotecas nativas (`.so`).

- Consulta la [guía para desarrolladores (japonés)](development.md) y el [entorno de compilación](build-environment.md) para ver las instrucciones de compilación y verificación.
- Informa de errores en [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues) indicando el modelo del dispositivo, las versiones del sistema operativo, de la app y de los servicios de actualización, y los pasos para reproducirlo.
- La aplicación se distribuye bajo la [Licencia MIT](../LICENSE). Las licencias y atribuciones de las bibliotecas pueden consultarse dentro de la app.

## Apoya el desarrollo

Si este proyecto te resulta útil, puedes apoyar mi trabajo a través de [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Apoya el desarrollo](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
