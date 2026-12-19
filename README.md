<div align="center">

<img src="art/icons/png/ignite-icon-256.png" alt="Logo de Ignite" width="150">

# Ignite

**Transferencia rápida y directa de archivos en tu red local (LAN).**

Sin internet. Sin servidores externos. Sin la nube.

Punto a punto, entre dispositivos de la misma red Wi-Fi.

<br>

`Android` · `Desktop (JVM)` · `Kotlin Multiplatform` · `Compose Multiplatform`

**Versión actual: `1.5.1`** · [Web](https://ignite.mergea.com.ar/) · [Descargar última release](https://github.com/andygoeshard/ignite/releases/latest) · [Changelog](./CHANGELOG.md)

</div>

---

## ✨ Qué hace

- 🔍 **Descubrimiento automático** — los dispositivos se detectan solos combinando UDP broadcast + mDNS/DNS-SD. Si un firewall o una VPN estorban, entra el plan C: escaneo de la subred `/24`. Abrí la app y aparecen los peers.
- 🤝 **Aprobación antes de recibir** — nadie te manda nada sin permiso: diálogo con **Aceptar / Cancelar / Más tarde**. "Más tarde" deja la conexión abierta 2 minutos con un banner de cuenta atrás.
- 🔢 **PIN de emparejamiento** — código de 6 dígitos que el emisor debe conocer (header `X-Ignite-Pin`). Regenerable desde la app.
- 💚 **Dispositivos confiables** — tras un envío exitoso el PIN queda recordado para ese dispositivo: la próxima vez se precarga solo (candadito 🔒). Podés olvidarlo cuando quieras.
- 📤 **Enviar en un toque** — cola de varios archivos, arrastrar y soltar en Desktop, atajo `Ctrl+O`.
- 📁 **Enviar carpetas** — seleccioná una carpeta y se envía entera preservando la estructura de subdirectorios en el receptor.
- 📡 **Fan-out 1→N** — enviá el mismo archivo a múltiples dispositivos en paralelo. Progreso en vivo por cada target.
- 📨 **Push de texto** — card "Mensaje de texto" siempre visible en Transmisión: escribí, elegí destino y enviá. Sin toggles.
- 📋 **Clipboard sync** — sincronización automática del clipboard entre dispositivos emparejados. Historial de los últimos 5 items.
- 🔒 **SHA-256 visible** — hash de integridad visible tanto al enviar como al recibir (tap para copiar).
- 🎛️ **Transmisión rediseñada (v1.5)** — dos sub-cards en la tarjeta de transmisión: "Mensaje de texto" arriba y "Archivos" abajo, cada una con su propio botón de envío. PIN compacto y compartido al pie.
- ⏸️ **Cancelar y reanudar** — cortá un envío o una recepción en cualquier momento; si la app se cerró a mitad de transferencia, al volver te lo avisa y retoma donde quedó.
- ♻️ **Anti-duplicados** — cada archivo tiene un ID estable (`SHA-256` de nombre+tamaño): reintentos y reconexiones no generan copias "(1)", "(2)".
- 📊 **Progreso neón en tiempo real** — barra con degradado verde→cian por archivo y total del lote, bytes transferidos y porcentaje.
- 🕓 **Historial persistente** — todos los envíos y recepciones quedan registrados en almacenamiento local JSON.
- 🔔 **Notificaciones nativas** — progreso en vivo tanto en Android como en Desktop, con sonido para mensajes de texto.
- 🎛️ **Accesibilidad** — respeta "reducir movimiento" del sistema (Android); listas con estados claros de carga/vacío/error y botón Reintentar.
- 🌑 **Look cyberpunk** — verde neón sobre negro puro, tipografía mono, cards redondeadas y logo con vida propia. La identidad del producto, no un modo.

> 🚀 "Ignite" nació para mover archivos grandes entre tus dispositivos sin subirlos a ningún lado.

---

## 📥 Descargas

Sitio oficial: [ignite.mergea.com.ar](https://ignite.mergea.com.ar/). La última
release se descarga desde [GitHub Releases](https://github.com/andygoeshard/ignite/releases/latest).
Los artefactos se generan localmente y se adjuntan a la release en GitHub.

| Plataforma | Archivos |
|---|---|
| Android | APK firmado (instalación directa) y AAB (Play Store) |
| macOS (Apple Silicon) | `.dmg` instalable, `.zip` portable (`.app` con Java incluido) y uber jar |

Los artefactos de esta release están en `release/`:

- `release/android/Ignite-1.5.1-android-release.apk` y `.aab`
- `release/macos-arm64/Ignite-1.5.1-macos-arm64.dmg`
- `release/macos-arm64/Ignite-1.5.1-macos-arm64-portable.zip`
- `release/macos-arm64/Ignite-macos-arm64-1.5.1-uber.jar`
- `release/macos-arm64/LEEME.txt` y `SHA256SUMS.txt`

> Para Windows/Linux hay que compilar el Desktop en cada sistema operativo con
> `./gradlew :desktopApp:packageReleaseDistributionForCurrentOS`.

### Compilar releases localmente

```bash
# Android firmado (requiere keystore.properties o variables IGNITE_*)
./gradlew :androidApp:assembleRelease :androidApp:bundleRelease

# Desktop macOS (DMG + .app + uber jar)
./gradlew :desktopApp:packageReleaseDmg \
          :desktopApp:createReleaseDistributable \
          :desktopApp:packageReleaseUberJarForCurrentOS
```

### Subir una release a GitHub

1. Crear un tag `v1.5.1` y pushearlo.
2. En GitHub, crear la release para ese tag (ej. **Ignite v1.5.1**) y adjuntar los
   archivos de `release/` listados arriba (`apk`, `aab`, `dmg`, `zip`, `jar`,
   `LEEME.txt` y `SHA256SUMS.txt`).

> Los builds de macOS son ad-hoc signed (no notarizados): el sistema puede pedir
> confirmación la primera vez. Para distribución pública sin advertencias hace
> falta Developer ID/notarización en macOS. Los builds de Windows no estarían
> firmados con certificado de código.

---

## 🧩 Stack

| Pieza | Tecnología |
|---|---|
| 🧠 Lenguaje | Kotlin 2.4 + Kotlin Multiplatform |
| 🎨 UI | Compose Multiplatform 1.11 |
| 🌐 Red | Ktor 3.5 (servidor embebido + cliente HTTP) |
| 📡 Descubrimiento | UDP broadcast (`48432`) + mDNS + escaneo de subred |
| 💾 Persistencia | JSON local (historial, dispositivos y PIN) |
| 💉 DI | Koin 4.2 |
| 🧭 Navegación | Navigation 3 |
| 📁 File picker | FileKit 0.15 |

### Features Fase 3 (implementadas)

| Feature | Descripción |
|---|---|
| 📁 Carpetas | Envío de carpetas completas con estructura preservada. Header `X-Ignite-Relative-Path` mantiene el árbol de subdirectorios. |
| 📡 Fan-out 1→N | Multi-selección de dispositivos, envío paralelo con `async/awaitAll`, progreso por target. |
| 📨 Push de texto | Card "Mensaje de texto" siempre visible en Transmisión, `POST /message`, sin aprobación, notificación con sonido. |
| 📋 Clipboard sync | `ClipboardMonitor` expect/actual (AWT polling / Android listener), `POST /clipboard`, historial. |
| 🔒 SHA-256 visible | Hash calculado durante transferencia, visible en "Recibidos recientemente" y snackbar. Tap para copiar. |

---

## 🎨 Branding (v1.0)

El logo es la llama diseñada en Inkscape, trazada a vectores y convertida 1:1 a Compose:

- **Pipeline**: `tools/logo.svg` es un SVG vectorial limpio (un único trazado con degradado lima `#B2EB63` → verde bosque). `tools/svg_to_compose.py` lo procesa y genera `FlameTraceMark` más los SVG de iconos con `--emit-svg`:
  - `python3 tools/svg_to_compose.py tools/logo.svg --emit-svg tools/logo_clean.svg`
  - `python3 tools/svg_to_compose.py tools/logo.svg --emit-svg tools/logo_adaptive_fg.svg --svg-margin 0.2`
  El trazado se limpió con Potrace desde el raster original: no tiene micro-grietas ni puntitos.
- **Logo vivo**: respira anclada a la base, el brillo pulsa con la respiración y un barrido de luz recorre la llama cada ~3s. `FlameTraceMark(animate = false)` la congela.
- **Preview**: `./gradlew :desktopApp:run -DmainClass=com.andyl.ignite.BrandPreviewKt` muestra el logo y las marcas alternativas a todos los tamaños.

---

## 🚀 Correrlo

```bash
# Desktop (JVM)
./gradlew :desktopApp:run

# Desktop con hot reload
./gradlew :desktopApp:hotRun --auto

# Android (APK debug)
./gradlew :androidApp:assembleDebug
```

Instalá el APK en un dispositivo y ejecutá Desktop en tu máquina (o dos teléfonos en la misma Wi-Fi) → se descubren solos → enviá un archivo.

### ⚠️ Para probar entre dispositivos

- **Misma red local** (misma subred Wi-Fi).
- Android: la app pide permisos de red/wi-fi (declarados en el `AndroidManifest.xml`). Concedelos si el sistema los pide.
- El puerto HTTP es `48213` y el de descubrimiento `48432`; si algún firewall de SO bloquea conexiones entrantes, abrilos.
- Si aun así no se ven (VPN, AP isolation), usá **Conectar por IP**: en Windows `ipconfig → IPv4`, en Mac `ifconfig | grep inet`.
- Los archivos recibidos en Desktop van a:
  - macOS: `~/Library/Application Support/com.andyl.ignite/received`
  - Windows: `%APPDATA%\com.andyl.ignite\received`
  - Linux: `~/.local/share/com.andyl.ignite/received`
- En Android se guardan en la carpeta de descargas configurada (elegible desde el perfil).

---

## 🔐 Seguridad y privacidad

- **Cero nube**: todo viaja directo por tu LAN; ningún byte sale a internet.
- **Autorización doble**: el receptor aprueba cada transferencia y valida el PIN del emisor.
- **Confianza explícita**: recordar un PIN es una decisión tuya por dispositivo, reversible desde la lista.
- TLS con certificado self-signed queda como *upgrade path* documentado (`TlsConfig`) para blindar contra sniffing pasivo en redes compartidas.

---

## 🏗️ Arquitectura

```
com.andyl.ignite
├── App.kt                    # raíz Compose (theme + Navigation 3)
├── di/                       # Koin: appModule + platformModule (expect/actual)
├── domain/                   # modelos y contratos puros
│   ├── model/                # Device, Transfer, Beacon
│   ├── DeviceDiscovery.kt    # contrato de descubrimiento
│   ├── FileSender.kt         # envío con Flow<Float> de progreso
│   ├── FileReceiver.kt       # recepción con aprobación y progreso
│   ├── PairingManager.kt     # PIN de emparejamiento (expect/actual)
│   ├── TrustedDevices.kt     # PIN recordado por dispositivo
│   └── TransferRepository.kt # historial (JSON local)
├── data/
│   ├── network/
│   │   ├── UdpDeviceDiscovery.kt      # broadcast UDP
│   │   ├── MdnsDeviceDiscovery.kt     # DNS-SD
│   │   ├── CompositeDeviceDiscovery.kt # merge de estrategias
│   │   ├── SubnetScannerDiscovery.kt  # fallback /24 anti-VPN
│   │   ├── KtorFileSender.kt          # reintentos, resume, uploadId
│   │   ├── KtorFileReceiver.kt        # aprobación, TTLs, anti-dupes
│   │   └── TlsConfig.kt               # upgrade path HTTPS
│   ├── db/                   # historial JSON por plataforma (JsonTransferDao)
│   ├── notification/         # notificaciones nativas (expect/actual)
│   ├── MotionSettings.kt     # "reducir movimiento" (#30)
│   └── Platform.kt           # AppStorage / DeviceInfo (expect/actual)
└── presentation/             # UI (MVI: Event / State / Effect)
    ├── MviViewModel.kt
    ├── navigation/
    ├── home/                 # card héroe de transmisión + dispositivos + recepción
    ├── history/
    ├── branding/             # FlameTraceMark (logo generado desde SVG) + marcas
    └── theme/                # paleta cyberpunk verde neón / negro
```

Detalle del patrón MVI y el flujo de transferencia en [`docs/architecture.md`](./docs/architecture.md).

---

## 🧪 Tests

```bash
./gradlew :shared:jvmTest
```

Cubre el pipeline completo: enviar → recibir (verifica contenido idéntico y progreso 100%),
detección de pares vía beacon UDP, recordatorio de PIN por dispositivo (`TrustedDevices`)
y lógica del ViewModel (aprobaciones diferidas, olvidar dispositivo, reanudación).

---

## 📦 Publicación Android

Ver [`docs/playstore.md`](./docs/playstore.md) para la firma del AAB, la upload
key, los assets de tienda y el checklist de Play Console. La política de
privacidad base está en [`docs/privacy-policy.md`](./docs/privacy-policy.md) y
el texto listo para publicar (más respuestas para Play Console) está en
[`docs/playstore-policies.md`](./docs/playstore-policies.md).

## 🗺️ Roadmap

- [x] 📁 Enviar carpetas completas con estructura preservada
- [x] 📡 Fan-out 1→N (envío paralelo a múltiples dispositivos)
- [x] 📨 Push de texto (modo rápido de mensajería)
- [x] 📋 Clipboard sync entre dispositivos
- [x] 🔒 SHA-256 visible en envíos y recepciones
- [ ] 📱 Target iOS (mDNS/NSD + servidor nativo)
- [x] 🗃️ Historial persistente multiplataforma (JSON local)
- [ ] 🗃️ Migrar historial JSON a SQLite/Room con migraciones
- [ ] ⚡ Delta sync (rsync-lite: solo bloques cambiados)
- [ ] 🚀 Chunks paralelos + benchmark in-app
- [ ] 🔐 TLS punto a punto con certificado self-signed + fingerprint pinning
- [ ] 📷 Emparejar por QR (PIN + fingerprint)
- [ ] 🌍 i18n (strings a recursos CMP)

---

## 📝 Changelog

Los cambios de cada versión están en [`CHANGELOG.md`](./CHANGELOG.md). La versión
actual es **1.5.1**.

---

## 📄 Licencia

MIT
