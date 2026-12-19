# Política de Privacidad de Ignite

**Última actualización:** 19 de diciembre de 2026

Ignite es una aplicación desarrollada por **Mergea** para transferir archivos,
carpetas, mensajes de texto y portapapeles entre dispositivos conectados a una
misma red local (LAN). El paquete Android es `com.andyl.ignite` y la versión
vigente de esta política corresponde a **Ignite 1.5.1**.

## 1. Resumen

Ignite funciona **punto a punto entre tus propios dispositivos**. No tiene
cuentas, no usa servidores de Mergea, no sube archivos a la nube y no incluye
publicidad, analítica ni rastreadores de terceros.

La app puede manejar archivos, mensajes, portapapeles y datos técnicos del
dispositivo **solo de forma local**, para descubrir dispositivos, autorizar
transferencias, mostrar el historial y recordar dispositivos de confianza.

## 2. Información que maneja la app

Siempre de forma local en el dispositivo:

- **Archivos y carpetas** que elegís enviar o recibir.
- **Mensajes de texto** enviados entre dispositivos.
- **Contenido del portapapeles**, solo si activás manualmente la sincronización
  de portapapeles. La app guarda un historial local acotado para mostrar los
  últimos elementos y te permite borrarlo.
- **Datos técnicos del dispositivo:** nombre visible, identificador aleatorio,
  PIN de emparejamiento, dirección IP local, dispositivos de confianza e
  historial de transferencias.
- **Cámara:** solo se usa si elegís escanear un código QR de emparejamiento. La
  imagen de la cámara no se almacena ni se envía al desarrollador.
- **Datos de red local:** dirección IP, nombre de red/dispositivos visibles en la
  LAN y estado de la conexión Wi-Fi, para descubrir y conectar dispositivos.

## 3. Para qué se usa

La información se usa únicamente para:

- descubrir otros dispositivos en la misma red local;
- autorizar, enviar y recibir transferencias entre tus dispositivos;
- mostrar el historial de envíos y recepciones;
- recordar dispositivos de confianza y el PIN de emparejamiento;
- sincronizar el portapapeles cuando lo activás;
- escanear un QR de emparejamiento cuando lo pedís.

## 4. Qué NO hace Ignite

- **No** envía archivos, mensajes, portapapeles ni datos a servidores de Mergea.
- **No** usa la nube, analytics, publicidad, crash reporting de terceros ni
  rastreadores.
- **No** recopila contactos, ubicación precisa, SMS, llamadas ni datos de salud.
- **No** vende ni comparte información con terceros.
- **No** crea cuentas ni requiere login.

Las transferencias viajan directamente entre los dispositivos que vos elegís,
dentro de tu red local. Si usás la app en una red compartida, tus dispositivos
pueden ser detectados por otros equipos de esa misma red, según el PIN y la
aprobación de cada envío.

## 5. Almacenamiento y eliminación

- Los archivos recibidos se guardan en el almacenamiento local del dispositivo,
  en la carpeta de descargas configurada o la ubicación que elijas.
- El historial de transferencias, los dispositivos de confianza, el PIN y el
  historial de portapapeles se guardan localmente en la app.
- Podés borrar el historial, olvidar dispositivos, limpiar el historial de
  portapapeles, cambiar la carpeta de descargas o desinstalar la app.
- Los archivos que recibiste permanecen en tu dispositivo hasta que los borres
  vos. Mergea no tiene copia de ellos.

## 6. Permisos de Android

- **Red / Wi-Fi / dispositivos cercanos:** descubrir y conectar dispositivos en la
  LAN y multicast.
- **Internet:** necesario para las conexiones locales entre dispositivos; la app
  no usa servidores externos.
- **Notificaciones:** mostrar progreso de transferencias y mensajes recibidos.
- **Servicio en primer plano (`dataSync`):** mantener una transferencia activa
  mientras la app está en segundo plano.
- **Cámara (opcional):** escanear códigos QR de emparejamiento. Podés usar el PIN
  manual sin dar permiso de cámara.

## 7. Seguridad

Ignite usa un PIN de 6 dígitos y aprobación explícita para recibir, y permite
recordar dispositivos de confianza. El hash SHA-256 de los archivos se muestra
para verificar integridad. En la versión 1.5.1 las transferencias se hacen por
HTTP dentro de la red local, sin TLS; por eso se recomienda usar Ignite en redes
de confianza y no compartir el PIN con desconocidos. Mergea no garantiza la
seguridad de una red Wi-Fi compartida ni puede proteger archivos una vez que
salieron de la app.

## 8. Menores

Ignite no está dirigida a menores de 13 años y no recopila conscientemente
información de menores.

## 9. Cambios

Podemos actualizar esta política para reflejar cambios en la app. La fecha de
“Última actualización” indica la versión vigente. Los cambios importantes se
comunicarán en la ficha de la app o en el sitio del proyecto.

## 10. Contacto

Para consultas sobre privacidad: **contacto@mergea.com.ar**
Sitio: **https://ignite.mergea.com.ar/** · **https://mergea.com.ar/**
