<div align="center">

<img src="art/icons/png/ignite-icon-256.png" alt="Logo de Ignite" width="150">

# Changelog de Ignite

**Transferencia rápida y directa de archivos en tu red local.**  
Sin internet. Sin servidores externos. Sin la nube.

[![Versión](https://img.shields.io/badge/versi%C3%B3n-1.5.1-B2EB63?style=for-the-badge&labelColor=00110A)](https://github.com/andygoeshard/ignite/releases/latest)
[![Descargar](https://img.shields.io/badge/Descargar-GitHub%20Releases-B2EB63?style=for-the-badge&logo=github&logoColor=00110A&labelColor=00110A)](https://github.com/andygoeshard/ignite/releases/latest)
[![Web](https://img.shields.io/badge/Web-ignite.mergea.com.ar-B2EB63?style=for-the-badge&logo=googlechrome&logoColor=00110A&labelColor=00110A)](https://ignite.mergea.com.ar/)

<img src="art/icons/playstore/ignite-feature-1024x500.png" alt="Ignite — Fast file transfer" width="720">

</div>

> Todos los cambios notables de **Ignite**. El formato sigue las ideas de
> [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## Índice

- [1.5.1 — 2026-12-19](#151---2026-12-19)
- [1.5.0 — 2026-08-28](#150---2026-08-28)
- [1.1.0 — 2026-08-23](#110---2026-08-23)
- [1.0.0 — 2026-08-22](#100---2026-08-22)

---

## [1.5.1] - 2026-12-19

| | |
|---|---|
| 🎨 **Logo** | Trazado vectorial limpio, sin micro-grietas ni puntitos, y todos los iconos regenerados. |
| 🔐 **Seguridad** | Path traversal bloqueado, PIN con límite de intentos y backups de Android desactivados. |
| 📦 **Release** | Android APK/AAB firmados + macOS DMG, portable y uber jar listos para GitHub Releases. |
| 🧪 **Calidad** | Tests de path traversal, lint release sin errores y AAB firmado verificado. |

### ✨ Added

- Artefactos de la release **1.5.1** listos para subir a GitHub/Play Store en
  `release/`: APK y AAB Android, DMG + portable + uber jar de macOS.
- Configuración de firma Android para release (upload key + Play App Signing) y
  generación de AAB.
- Protección contra path traversal en `/upload` y `/upload/status`
  (`SafePaths.kt` + tests).
- Límite de intentos de PIN por host para cortar fuerza bruta en la LAN.
- Documentación de Play Store: `docs/playstore.md`,
  `docs/playstore-policies.md`, política de privacidad y checklist de consola.
- CI de Android (tests, lint release y APK debug).
- Logo vectorial limpio (`tools/logo.svg`) y regeneración de todos los iconos.

### 🔄 Changed

- Android: `versionName` **1.5.1**, `versionCode` **4**.
- Desktop: `packageVersion` **1.5.1**.
- El foreground service ahora se inicia desde una Activity visible y se detiene
  al pausar el receptor.
- `allowBackup=false` en Android y cámara declarada como hardware opcional.
- Se quitó Compose Tooling del release (sin `PreviewActivity` exportada).
- `tools/svg_to_compose.py` soporta gradientes SVG; `FlameTraceMark` pasó de un
  trazado con micro-grietas a un único path limpio (~10 KB).
- Limpieza de artefactos de release versionados en git; keystores ignorados.

### 🐛 Fixed

- **Logo con puntitos negros**: se limpió el trazado vectorial con Potrace y se
  regeneraron los iconos de Android, Play Store, macOS, Windows y desktop.
- `TransferForegroundService.onDestroy` ahora detiene servidor y descubrimiento
  de forma confiable.
- `MainActivity` ya no duplica ni pierde el multicast lock.
- `/upload/status` escapa correctamente el nombre de archivo en el JSON.
- README actualizado (descargas, releases, persistencia real y branding).

### 🔐 Security

- Se eliminó el endpoint debug `/pin`.
- Backups de Android deshabilitados para no respaldar PIN, dispositivos
  confiables ni historial.

---

## [1.5.0] - 2026-08-28

### ✨ Added

- Rediseño de la tarjeta de transmisión: sub-cards separadas para mensaje de
  texto y archivos.
- Push de texto entre dispositivos.
- Envío de carpetas preservando la estructura de subdirectorios.
- Fan-out 1 → N con progreso por destino.
- Sincronización de portapapeles e historial de los últimos elementos.
- Hash SHA-256 visible en envíos y recepciones.
- Historial persistente local de transferencias.

---

## [1.1.0] - 2026-08-23

### ✨ Added

- Políticas por dispositivo: preguntar, auto-aceptar o silencioso.
- Emparejamiento por QR y PIN manual bidireccional.
- Miniaturas en el diálogo de aprobación.
- Tray y drop zone en Desktop; pausa/reanudación del receptor sincronizada.
- Publicación de archivos recibidos en `Download/Ignite` y selector de carpeta
  en Android.

### 🐛 Fixed

- Falso error de envío después de un `200 OK`.
- Visibilidad de descargas y apertura de carpeta en Android.

---

## [1.0.0] - 2026-08-22

### ✨ Added

- Primera versión: transferencia de archivos punto a punto en la red local.
- Descubrimiento por UDP broadcast y mDNS, con fallback de escaneo de subred.
- PIN de emparejamiento, aprobación antes de recibir y dispositivos confiables.
- Cola de envío y app de escritorio (macOS, Windows y Linux).

---

<div align="center">

**Ignite** · [Web](https://ignite.mergea.com.ar/) · [GitHub](https://github.com/andygoeshard/ignite) · [Releases](https://github.com/andygoeshard/ignite/releases/latest)

</div>
