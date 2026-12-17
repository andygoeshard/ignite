# Publicación en Google Play — Ignite

Checklist operativo para publicar `com.andyl.ignite`. La parte técnica de
empaquetado y firma ya está configurada en el repo; lo que sigue es lo que hay
que completar en Play Console y verificar en cada release.

## 1. Firma y build

### Upload key

La upload key **no se versiona**. En esta máquina quedó en:

- Keystore: `~/.ignite/ignite-upload.jks`
- Credenciales: `~/.ignite/keystore.properties` (permisos `600`)

Hacé backup de **ambos archivos** en un lugar seguro. Si se pierden, hay que
pedir un reset de upload key a Google (no se puede recuperar la clave).

También se puede usar un `keystore.properties` en la raíz del proyecto
(ignorado por git) o variables de entorno:

```bash
export IGNITE_STORE_FILE=/ruta/a/ignite-upload.jks
export IGNITE_STORE_PASSWORD='...'
export IGNITE_KEY_ALIAS=ignite-upload
export IGNITE_KEY_PASSWORD='...'
```

Ver `keystore.properties.example`.

### Generar el AAB firmado

```bash
./gradlew :androidApp:bundleRelease
```

Salida:

```
androidApp/build/outputs/bundle/release/androidApp-release.aab
```

Verificar que esté firmado:

```bash
jarsigner -verify -verbose -certs androidApp/build/outputs/bundle/release/androidApp-release.aab | tail -5
```

Al crear la app en Play Console:

1. Elegir **Play App Signing** (Google guarda la app signing key).
2. Subir `androidApp-release.aab` a **Internal testing** primero.
3. Guardar el `mapping.txt` de R8 para cada release:
   `androidApp/build/outputs/mapping/release/mapping.txt`.

### Versionado

- `versionCode` actual: `3` (`androidApp/build.gradle.kts`).
- `versionName` actual: `1.5.0`.
- Cada AAB subido a Play debe tener un `versionCode` **mayor** al último
  aceptado. No reutilizar códigos.

## 2. Play Console

### Ficha de la app

- Nombre: `Ignite`
- Paquete: `com.andyl.ignite`
- Categoría sugerida: `Herramientas` (Tools)
- Email de contacto: completar
- Sitio web: opcional
- Política de privacidad: publicar `docs/privacy-policy.md` en una URL pública
  (GitHub Pages, Notion, sitio propio, etc.) y pegar el enlace.

### Store listing

Assets generados:

- Ícono 512×512: `art/icons/playstore/ignite-playstore-512.png`
- Feature graphic 1024×500: `art/icons/playstore/ignite-feature-1024x500.png`
- Screenshots: **pendiente** (2–8 capturas del teléfono, mínimo 320 px de
  ancho; ideal 1080×1920 o similar).

Textos sugeridos:

**Short description (≤ 80 caracteres)**

```
Transferí archivos entre dispositivos en tu red local, sin nube ni internet.
```

**Full description**

```
Ignite mueve archivos entre tus dispositivos usando solo tu red Wi-Fi local.

• Sin internet, sin servidores externos y sin nube.
• Descubrimiento automático de dispositivos (UDP + mDNS).
• Aprobación antes de recibir y PIN de 6 dígitos.
• Envío de archivos, carpetas, mensajes de texto y sincronización de portapapeles opcional.
• Reanudación de transferencias cortadas y verificación SHA-256.
• Historial local de envíos y recepciones.
• Diseño oscuro con acentos neón.

Ideal para pasar fotos, videos, backups o archivos grandes entre tu teléfono y
tu computadora sin subirlos a ningún servicio.
```

### App content

- **Data safety:** declarar con precisión:
  - La app no envía datos a servidores del desarrollador.
  - No hay analytics, ads ni crash reporting de terceros.
  - Archivos, mensajes y portapapeles se transmiten **solo entre dispositivos
    del usuario en la misma LAN**; no se recopilan en la nube.
  - El portapapeles es opt-in y se puede desactivar.
  - El historial y los dispositivos confiables se guardan localmente.
- **Ads:** No.
- **Content rating:** completar el cuestionario IARC. Es una app de utilidad con
  contenido generado por el usuario (archivos/mensajes) transferido P2P.
- **Target audience:** definir (la app no está dirigida a niños).
- **News app / COVID / government / financial / health:** No.
- **App access:** no hay login. En las notas para el revisor explicar:
  - Hace falta un segundo dispositivo (otro Android o la app de escritorio).
  - Ambos en la misma red Wi-Fi.
  - Abrir la app, leer el PIN, elegir el peer y enviar un archivo.
  - Si el revisor no tiene segundo dispositivo, adjuntar un video corto del
    flujo completo.
- **Foreground service declaration:** declarar `dataSync` y explicar que se usa
  para recibir/enviar archivos mientras la app está en segundo plano. Mencionar
  que el receptor se puede pausar desde la UI (`⏻`).
- **Permisos sensibles:** cámara (solo para escanear QR), notificaciones
  (progreso), Wi-Fi/red local, foreground service de sincronización.

### Testing y rollout

1. **Internal testing**: subir el AAB firmado, instalar desde el link interno.
2. **Closed testing**: para cuentas personales nuevas, Play exige un período de
   pruebas con testers antes de producción (verificá el número vigente en la
   consola). Aprovechar para probar:
   - envío Android → Android y Android → Desktop,
   - archivos grandes y reanudación,
   - carpetas, mensajes, portapapeles,
   - pausar/reanudar receptor,
   - permisos denegados.
3. **Pre-launch report**: revisar crashes, ANRs, accesibilidad y rendimiento.
4. **Producción**: staged rollout (por ejemplo 10% → 50% → 100%).

### En cada release

- [ ] Subir `versionCode` y `versionName`.
- [ ] Generar AAB firmado.
- [ ] Subir `mapping.txt`.
- [ ] Completar notas de la versión.
- [ ] Revisar pre-launch report.
- [ ] Verificar que el AAB tenga el `targetSdk` vigente.
- [ ] Confirmar que no se subieron keystores, `keystore.properties` ni `.env`.

## 3. Pendientes técnicos recomendados

- **TLS/pinning** para el HTTP local (hoy es cleartext en LAN).
- **Foreground service**: Android 15 limita `dataSync` a 6 horas; si se necesita
  recepción permanente, evaluar `connectedDevice`/`specialUse` y justificarlo en
  Play Console.
- **Portapapeles**: en Android 10+ el acceso en background está restringido; la
  sincronización funciona principalmente en foreground.
- **Dependencias**: `material3` y `lifecycle` están en alpha/beta; fijar
  versiones estables antes de producción.
- **Tests instrumentados** para el flujo de recepción y permisos.
- **Room**: el historial usa JSON (`JsonTransferDao`); si se retoma Room, activar
  export de schemas y migraciones.
- **Rate limiting**: ya hay límite básico de intentos de PIN por host.
- **Cleartext**: `network_security_config.xml` permite HTTP global porque la app
  solo habla con IPs privadas; documentarlo en la ficha de privacidad.
