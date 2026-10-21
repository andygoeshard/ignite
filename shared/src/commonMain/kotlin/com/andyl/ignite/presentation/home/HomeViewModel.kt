package com.andyl.ignite.presentation.home

import androidx.lifecycle.viewModelScope
import com.andyl.ignite.data.AppStorage
import com.andyl.ignite.data.DeviceInfo
import com.andyl.ignite.data.revealInFileManager
import com.andyl.ignite.data.supportsCustomDownloadDir
import com.andyl.ignite.domain.DeviceDiscovery
import com.andyl.ignite.domain.FileReceiver
import com.andyl.ignite.domain.FileSender
import com.andyl.ignite.domain.IncomingEvent
import com.andyl.ignite.domain.PairingManager
import com.andyl.ignite.domain.TransferNotifier
import com.andyl.ignite.domain.TransferRepository
import com.andyl.ignite.domain.TrustPolicy
import com.andyl.ignite.presentation.format.formatSize
import com.andyl.ignite.domain.TrustedDevices
import com.andyl.ignite.domain.model.Device
import com.andyl.ignite.domain.model.Transfer
import com.andyl.ignite.domain.model.TransferError
import com.andyl.ignite.presentation.MviViewModel
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HomeViewModel(
    private val discovery: DeviceDiscovery,
    private val sender: FileSender,
    private val receiver: FileReceiver,
    private val repository: TransferRepository,
    private val deviceInfo: DeviceInfo,
    private val storage: AppStorage,
    private val notifier: TransferNotifier,
    private val pairingManager: PairingManager,
    private val httpClient: io.ktor.client.HttpClient? = null,
    private val enablePrune: Boolean = true,
    private val trustedDevices: TrustedDevices? = null,
    private val receiverController: com.andyl.ignite.domain.ReceiverController? = null,
    private val textSender: com.andyl.ignite.domain.TextSender? = null,
    private val clipboardMonitor: com.andyl.ignite.domain.ClipboardMonitor? = null,
    /** Drops de la ventana drop zone (desktop); null en Android. */
    externalDrops: kotlinx.coroutines.flow.Flow<List<String>>? = null,
) : MviViewModel<HomeEvent, HomeState, HomeEffect>() {

    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    private val lastSeenByDevice = mutableMapOf<String, Long>()
    private val startedAt = System.currentTimeMillis()
    private val json = Json { ignoreUnknownKeys = true }
    private var sendJob: Job? = null
    private var outcomeJob: Job? = null
    private var approvalTimerJob: Job? = null

    override fun initialState(): HomeState {
        val trusted = runCatching { trustedDevices?.all().orEmpty() }.getOrDefault(emptyList())
        return HomeState(
            deviceName = runCatching { deviceInfo.deviceName }.getOrDefault(""),
            localIp = getLocalIp(),
            showWelcome = runCatching { !deviceInfo.hasCustomName }.getOrDefault(false),
            downloadPath = runCatching { storage.displayPath() }.getOrDefault(""),
            canChooseDownloadDir = supportsCustomDownloadDir,
            myPin = runCatching { pairingManager.getPin() }.getOrDefault(""),
            trustedIds = trusted.map { it.deviceId }.toSet(),
            devicePolicies = trusted.associate { it.deviceId to it.policy },
        )
    }

    private fun isPhysicalWifiInterface(ni: java.net.NetworkInterface): Boolean {
        val n = ni.name.lowercase()
        return !(n.startsWith("utun") || n.startsWith("feth") || n.startsWith("awdl") || n.startsWith("llw") || n.startsWith("bridge") || n == "lo0")
    }

    private fun getLocalIp(): String = runCatching {
        // Prioriza en0/wlan0 (Wi-Fi real) y evita 10.243.x de VPN
        java.net.NetworkInterface.getNetworkInterfaces().asSequence()
            .filter { it.isUp && !it.isLoopback && isPhysicalWifiInterface(it) }
            .flatMap { it.inetAddresses.asSequence() }
            .filter { !it.isLoopbackAddress && it is java.net.Inet4Address && it.hostAddress?.startsWith("192.168.") == true }
            .map { it.hostAddress ?: "" }
            .firstOrNull() ?: run {
            // Fallback a cualquier 192.168
            java.net.NetworkInterface.getNetworkInterfaces().asSequence()
                .filter { it.isUp && !it.isLoopback }
                .flatMap { it.inetAddresses.asSequence() }
                .filter { !it.isLoopbackAddress && it is java.net.Inet4Address }
                .map { it.hostAddress ?: "" }
                .firstOrNull { it.startsWith("192.168.") } ?: run {
                // Último recurso (emulador: 10.0.2.15): cualquier IPv4 no-loopback
                java.net.NetworkInterface.getNetworkInterfaces().asSequence()
                    .filter { it.isUp && !it.isLoopback }
                    .flatMap { it.inetAddresses.asSequence() }
                    .filter { !it.isLoopbackAddress && it is java.net.Inet4Address }
                    .mapNotNull { it.hostAddress }
                    .firstOrNull() ?: ""
            }
        }
    }.getOrDefault("")

    init {
        startInfrastructure()
        collectDevices()
        if (enablePrune) pruneStaleDevices()
        collectIncomingEvents()
        recoverInterrupted()
        observeReceiverPower()
        externalDrops?.onEach { paths -> onExternalDrop(paths) }?.launchIn(viewModelScope)
    }

    /** Fase 2a: archivos soltados en la drop zone → cola + envío automático. */
    private fun onExternalDrop(paths: List<String>) {
        var added = 0
        paths.forEach { path ->
            val meta = runCatching { com.andyl.ignite.data.transferMeta(path) }.getOrNull() ?: return@forEach
            addFile(com.andyl.ignite.presentation.home.PendingFile(path, meta.first, meta.second))
            added++
        }
        if (added == 0) return
        if (state.value.selectedDevice != null) {
            send()
        } else {
            showNote("$added file(s) ready — choose a device")
        }
    }

    /** El estado ⏻ vive en ReceiverController: la UI refleja cambios hechos desde el tray. */
    private fun observeReceiverPower() {
        receiverController?.active?.onEach { active ->
            updateState { it.copy(receiverActive = active) }
        }?.launchIn(viewModelScope)
    }

    /**
     * #27: al arrancar, las transferencias que quedaron IN_PROGRESS de una
     * sesión anterior se marcan INTERRUPTED y se avisan en la UI. El protocolo
     * permite reanudar por offset, pero no persistimos la ruta de origen, así
     * que v1 sólo informa y deja el registro visible en historial.
     */
    private fun recoverInterrupted() {
        viewModelScope.launch {
            runCatching {
                val stale = repository.observeTransfers().first()
                    .filter { it.status == Transfer.Status.IN_PROGRESS }
                stale.forEach { repository.upsert(it.copy(status = Transfer.Status.INTERRUPTED)) }
                if (stale.isNotEmpty()) {
                    println("[Ignite][VM] ${stale.size} transferencias interrumpidas de la sesión anterior")
                    updateState { s ->
                        s.copy(
                            interrupted = stale.map {
                                InterruptedTransferUi(it.fileName, it.peerName, it.sizeBytes, it.progress)
                            },
                        )
                    }
                }
            }.onFailure { println("[Ignite][VM] sweep de interrumpidas falló: ${it.message}") }
        }
    }

    private fun startInfrastructure() {
        viewModelScope.launch {
            receiver.start()
            discovery.start()
            runCatching { notifier.onIdle(deviceInfo.deviceName) }
        }
    }

    private fun collectDevices() {
        discovery.devices
            .onEach { device ->
                val isNew = device.id !in lastSeenByDevice
                lastSeenByDevice[device.id] = System.currentTimeMillis()
                val updated = (_devices.value.filterNot { it.id == device.id } + device)
                    .sortedBy { it.name.lowercase() }
                _devices.value = updated
                updateState { state -> state.copy(devices = updated) }
                if (isNew && System.currentTimeMillis() - startedAt > CONNECT_GRACE_MS) {
                    showNote("${device.name} connected")
                }
            }
            .catch { error ->
                updateState { state -> state.copy(isScanning = false, error = "Discovery failed") }
            }
            .launchIn(viewModelScope)
    }

    private fun pruneStaleDevices() {
        viewModelScope.launch {
            while (isActive) {
                delay(PRUNE_INTERVAL_MS)
                val cutoff = System.currentTimeMillis() - STALE_AFTER_MS
                val staleIds = lastSeenByDevice.filterValues { it < cutoff }.keys.toList()
                if (staleIds.isEmpty()) continue
                staleIds.forEach { lastSeenByDevice.remove(it) }
                val staleNames = _devices.value.filter { it.id in staleIds }.map { it.name }
                val updated = _devices.value.filter { it.id !in staleIds }
                _devices.value = updated
                updateState { state ->
                    state.copy(
                        devices = updated,
                        selectedDevice = state.selectedDevice?.takeIf { it.id !in staleIds },
                        selectedDevices = state.selectedDevices.filter { it.id !in staleIds }.toSet(),
                    )
                }
                if (!state.value.showWelcome) {
                    showNote("${staleNames.joinToString(", ")} disconnected")
                }
            }
        }
    }

    private fun collectIncomingEvents() {
        receiver.incomingEvents
            .onEach { event ->
                when (event) {
                    is IncomingEvent.AwaitingApproval -> {
                        val existing = state.value.incoming
                        // Mismo upload reintentando: no re-emitir prompt ni nota
                        if (existing is IncomingUi.AwaitingApproval && existing.transferId == event.transferId) {
                            return@onEach
                        }
                        // Solicitud nueva mientras había una (defered o no): la anterior muere
                        if (existing is IncomingUi.AwaitingApproval) {
                            viewModelScope.launch {
                                runCatching { receiver.decideApproval(existing.transferId, false) }
                            }
                            approvalTimerJob?.cancel()
                        }
                        updateState { state ->
                            state.copy(
                                incoming = IncomingUi.AwaitingApproval(
                                    fileName = event.fileName,
                                    peerName = event.peerDeviceName?.takeIf { it.isNotBlank() } ?: peerName(event.peerHost),
                                    sizeBytes = event.totalBytes,
                                    transferId = event.transferId,
                                    peerHost = event.peerHost,
                                    peerDeviceId = event.peerDeviceId,
                                    deferred = false,
                                    expiresAtMillis = System.currentTimeMillis() + APPROVAL_WINDOW_MS,
                                ),
                            )
                        }
                        showNote("\"${event.fileName}\" from ${event.peerDeviceName?.takeIf { it.isNotBlank() } ?: peerName(event.peerHost)} wants to send you a file")

                        // La miniatura puede haber llegado antes que el upload; si no,
                        // reintenta un par de veces antes de rendirse (icono genérico).
                        val transferId = event.transferId
                        viewModelScope.launch {
                            repeat(PREVIEW_POLL_ATTEMPTS) {
                                val bytes = runCatching { receiver.pendingPreview(transferId) }.getOrNull()
                                if (bytes != null) {
                                    updateState { state ->
                                        val current = state.incoming as? IncomingUi.AwaitingApproval
                                        if (current?.transferId == transferId) {
                                            state.copy(incoming = current.copy(previewBytes = bytes))
                                        } else {
                                            state
                                        }
                                    }
                                    return@launch
                                }
                                delay(PREVIEW_POLL_MS)
                            }
                        }
                    }

                    is IncomingEvent.Started -> {
                        updateState { state ->
                            state.copy(
                                incoming = IncomingUi.Receiving(
                                    fileName = event.fileName,
                                    peerName = peerName(event.peerHost),
                                    sizeBytes = event.totalBytes,
                                ),
                            )
                        }
                        notifyIncoming(event.peerDeviceId) { notifier.onReceiving(event.fileName, 0, event.totalBytes, 0f) }
                    }

                    is IncomingEvent.Progress -> {
                        updateState { state ->
                            val current = state.incoming
                            if (current is IncomingUi.Receiving && current.fileName == event.fileName) {
                                state.copy(
                                    incoming = current.copy(
                                        receivedBytes = event.receivedBytes,
                                        sizeBytes = event.totalBytes,
                                        progress = event.progress,
                                    ),
                                )
                            } else {
                                state
                            }
                        }
                        notifyIncoming(event.peerDeviceId) {
                            notifier.onReceiving(event.fileName, event.receivedBytes, event.totalBytes, event.progress)
                        }
                    }

                    is IncomingEvent.Completed -> {
                        approvalTimerJob?.cancel()
                        // Publicar en la carpeta visible del usuario (Descargas/Ignite
                        // o la carpeta que eligió). Desktop: identidad.
                        val finalPath = withContext(Dispatchers.IO) {
                            runCatching { com.andyl.ignite.data.publishReceivedFile(event.path) }
                                .onFailure { println("[Ignite][ERROR] no se pudo publicar '${event.fileName}': ${it.message}") }
                                .getOrElse { event.path }
                        }
                        updateState { state ->
                            state.copy(
                                incoming = null,
                                recentReceived = (
                                    listOf(ReceivedFileUi(event.fileName, finalPath, event.sizeBytes, sha256 = event.sha256)) +
                                        state.recentReceived
                                    ).distinctBy { it.path }.take(MAX_RECENT),
                            )
                        }
                        notifyIncoming(event.peerDeviceId) { notifier.onCompleted(event.fileName, isSending = false) }
                        if (event.sha256 != null) {
                            showNote("✅ \"${event.fileName}\" received · SHA-256: ${event.sha256.take(16)}…")
                        }
                    }

                    is IncomingEvent.Failed -> {
                        approvalTimerJob?.cancel()
                        updateState { state -> state.copy(incoming = null) }
                        showNote("Could not receive \"${event.fileName}\": ${event.message ?: "unknown error"}")
                        runCatching { notifier.onFailed(event.fileName, event.message) }
                    }

                    is IncomingEvent.TextMessageReceived -> {
                        val msg = TextMessageUi(
                            text = event.text,
                            senderName = event.senderName,
                            senderHost = event.peerHost,
                            timestamp = System.currentTimeMillis(),
                        )
                        updateState { s ->
                            s.copy(receivedTextMessages = listOf(msg) + s.receivedTextMessages)
                        }
                        runCatching { notifier.onTextReceived(event.senderName, event.text) }
                        showNote("📝 Message from ${event.senderName}: \"${event.text.take(60)}${if (event.text.length > 60) "…" else ""}\"")
                    }

                    is IncomingEvent.ClipboardReceived -> {
                        val item = com.andyl.ignite.domain.model.ClipboardItem(
                            content = event.content,
                            sourceName = event.senderName,
                            sourceHost = event.peerHost,
                            timestamp = System.currentTimeMillis(),
                        )
                        updateState { s ->
                            s.copy(
                                clipboardHistory = listOf(item) + s.clipboardHistory,
                                lastRemoteClipboard = event.content,
                            )
                        }
                        clipboardMonitor?.setText(event.content)
                        showNote("📋 Clipboard from ${event.senderName}: \"${event.content.take(40)}${if (event.content.length > 40) "…" else ""}\"")
                        // Clear the remote flag after a short delay to avoid echo
                        viewModelScope.launch {
                            kotlinx.coroutines.delay(1500)
                            updateState { it.copy(lastRemoteClipboard = null) }
                        }
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun peerName(host: String): String =
        _devices.value.firstOrNull { it.host == host }?.name ?: host

    /** Política de recepción vigente para un par (ASK si es desconocido). */
    private fun policyOf(peerDeviceId: String?): TrustPolicy =
        peerDeviceId
            ?.let { runCatching { trustedDevices?.policyFor(it) }.getOrNull() }
            ?: TrustPolicy.ASK

    /** SILENT = sin ruido de sistema; el progreso in-app queda. */
    private fun notifyIncoming(silentPeerId: String?, block: () -> Unit) {
        if (policyOf(silentPeerId) == TrustPolicy.SILENT) return
        runCatching { block() }
    }

    override fun onEventImpl(event: HomeEvent) {
        when (event) {
            HomeEvent.OnRefresh -> refresh()
            is HomeEvent.OnDeviceSelected -> onDeviceSelected(event.device)
            is HomeEvent.OnFileSelected -> addFile(event.file)
            is HomeEvent.OnFileCleared -> {
                updateState { it.copy(pendingFiles = it.pendingFiles.filterNot { f -> f.path == event.file.path }) }
            }
            is HomeEvent.OnFolderSelected -> onFolderSelected(event.folderPath)
            HomeEvent.OnSendClick -> send()
            HomeEvent.OnProfileClick -> updateState { it.copy(showProfileDialog = true) }
            HomeEvent.OnDialogDismiss -> updateState { it.copy(showProfileDialog = false, showWelcome = false, showPinDialog = false) }
            is HomeEvent.OnRenameConfirm -> rename(event.name)
            HomeEvent.OnDismissIncoming -> updateState { it.copy(incoming = null) }
            is HomeEvent.OnOpenReceivedFolder -> openFolder(event.file.path)
            is HomeEvent.OnDownloadDirPicked -> setDownloadDir(event.path)
            is HomeEvent.OnTargetPinChanged -> updateState { it.copy(targetPin = event.pin.filter { c -> c.isDigit() }.take(6)) }
            HomeEvent.OnRegeneratePin -> regeneratePin()
            HomeEvent.OnApproveIncoming -> decideApproval(true)
            is HomeEvent.OnApproveIncomingAlways -> approveAndTrust(event.deviceId)
            HomeEvent.OnRejectIncoming -> decideApproval(false)
            HomeEvent.OnIncomingDeferred -> deferApproval()
            is HomeEvent.OnForgetDevice -> forgetDevice(event.deviceId, event.name)
            is HomeEvent.OnCycleDevicePolicy -> cyclePolicy(event.deviceId)
            HomeEvent.OnTogglePinDialog -> updateState { it.copy(showPinDialog = !it.showPinDialog, myPin = runCatching { pairingManager.getPin() }.getOrDefault(it.myPin)) }
            HomeEvent.OnShowPairQr -> updateState {
                it.copy(
                    showPairQrDialog = !it.showPairQrDialog,
                    myPin = runCatching { pairingManager.getPin() }.getOrDefault(it.myPin),
                )
            }
            is HomeEvent.OnQrScanned -> viewModelScope.launch { pairFromQr(event.raw) }
            HomeEvent.OnToggleReceiverActive -> viewModelScope.launch { toggleReceiver() }
            is HomeEvent.OnManualIpChanged -> updateState { it.copy(manualIp = event.ip.trim().take(45)) }
            HomeEvent.OnManualConnect -> viewModelScope.launch { connectManual() }
            HomeEvent.OnCancelSend -> cancelSend()
            HomeEvent.OnDismissInterrupted -> updateState { it.copy(interrupted = emptyList()) }
            is HomeEvent.OnTextInputChanged -> updateState { it.copy(textInput = event.text) }
            HomeEvent.OnSendText -> sendText()
            is HomeEvent.OnDismissTextMessage -> updateState { s ->
                s.copy(receivedTextMessages = s.receivedTextMessages.toMutableList().apply { removeAt(event.index) })
            }
            is HomeEvent.OnEditTextMessage -> updateState { it.copy(textInput = event.text) }
            HomeEvent.OnToggleClipboardSync -> toggleClipboardSync()
            is HomeEvent.OnPasteFromClipboardHistory -> {
                val item = state.value.clipboardHistory.getOrNull(event.index) ?: return
                clipboardMonitor?.setText(item.content)
                showNote("Pasted: \"${item.content.take(40)}…\"")
            }
            HomeEvent.OnClearClipboardHistory -> updateState { it.copy(clipboardHistory = emptyList()) }
        }
    }

    /** Cancelación del usuario: transición inmediata a Cancelling, idempotente. */
    private fun cancelSend() {
        val current = state.value.sendSession
        if (current !is SendSession.Sending && current !is SendSession.FanOutSending) return
        val job = sendJob ?: return
        updateState { it.copy(sendSession = SendSession.Cancelling(current)) }
        showNote("Cancelling transfer…")
        job.cancel()
    }

    /**
     * Selección de dispositivo: toggle en el set multi-selección.
     * Si es la primera selección y tiene PIN guardado, se precarga.
     */
    private fun onDeviceSelected(device: Device) {
        val current = state.value.selectedDevices
        val isCurrentlySelected = current.any { it.id == device.id }
        val newSet = if (isCurrentlySelected) {
            current.filter { it.id != device.id }.toSet()
        } else {
            current + device
        }
        val trustedPin = runCatching { trustedDevices?.pinFor(device.id) }.getOrNull()
        updateState { state ->
            state.copy(
                selectedDevices = newSet,
                selectedDevice = newSet.firstOrNull(), // backward compat: el primero del set
                targetPin = if (!isCurrentlySelected && trustedPin != null) trustedPin.pin.orEmpty() else state.targetPin,
                pinRememberedFor = if (!isCurrentlySelected && trustedPin != null) device.name else state.pinRememberedFor,
            )
        }
        if (!isCurrentlySelected && trustedPin != null) showNote("PIN remembered from ${device.name} — ready to send")
    }

    private fun forgetDevice(deviceId: String, name: String) {
        val removed = runCatching { trustedDevices?.forget(deviceId) ?: false }.getOrDefault(false)
        if (!removed) return
        updateState { state ->
            state.copy(
                trustedIds = state.trustedIds - deviceId,
                devicePolicies = state.devicePolicies - deviceId,
                selectedDevices = state.selectedDevices.filter { it.id != deviceId }.toSet(),
                targetPin = if (state.selectedDevice?.id == deviceId) "" else state.targetPin,
                pinRememberedFor = state.pinRememberedFor?.takeIf { state.selectedDevice?.id != deviceId },
            )
        }
        showNote("Forgot $name — will ask for PIN again and prompt before accepting")
    }

    private fun decideApproval(approved: Boolean) {
        val pending = state.value.incoming as? IncomingUi.AwaitingApproval ?: return
        approvalTimerJob?.cancel()
        viewModelScope.launch {
            runCatching { receiver.decideApproval(pending.transferId, approved) }
        }
        updateState { it.copy(incoming = null) }
        showNote(if (approved) "Accepted \"${pending.fileName}\" — receiving…" else "Rejected \"${pending.fileName}\"")
    }

    /**
     * Momento AirDrop: aprobar Y marcar al emisor para que la próxima entre
     * sin preguntar (política AUTO).
     */
    private fun approveAndTrust(deviceId: String) {
        val pending = state.value.incoming as? IncomingUi.AwaitingApproval ?: return
        if (deviceId != pending.peerDeviceId) {
            // Identidad desalineada: aprobación simple, sin tocar confianza.
            decideApproval(true)
            return
        }
        val ok = runCatching {
            val existing = trustedDevices?.pinFor(deviceId)
            if (existing != null) {
                trustedDevices?.setPolicy(deviceId, TrustPolicy.AUTO) != null
            } else {
                trustedDevices?.remember(
                    deviceId = deviceId,
                    name = pending.peerName,
                    host = pending.peerHost.ifBlank { "desconocido" },
                    pin = null,
                    policy = TrustPolicy.AUTO,
                ) != null || true // remember() es Unit; la confianza quedó registrada igual
            }
        }.getOrDefault(false)
        decideApproval(true)
        if (ok) {
            updateState { it.copy(trustedIds = it.trustedIds + deviceId, devicePolicies = it.devicePolicies + (deviceId to TrustPolicy.AUTO)) }
            showNote("Done — from now on ${pending.peerName} will be accepted without asking")
        }
    }

    /** ASK → AUTO → SILENT → ASK sobre un dispositivo confiable. */
    private fun cyclePolicy(deviceId: String) {
        val current = state.value.devicePolicies[deviceId] ?: TrustPolicy.ASK
        val next = when (current) {
            TrustPolicy.ASK -> TrustPolicy.AUTO
            TrustPolicy.AUTO -> TrustPolicy.SILENT
            TrustPolicy.SILENT -> TrustPolicy.ASK
        }
        if (next == TrustPolicy.ASK) {
            // Volver a preguntar = seguir confiado pero con prompt (pin recordado intacto)
            val ok = runCatching { trustedDevices?.setPolicy(deviceId, TrustPolicy.ASK) != null }.getOrDefault(false)
            if (!ok) {
                showNote("Send or receive something from that device first")
                return
            }
        } else {
            val existing = runCatching { trustedDevices?.pinFor(deviceId) }.getOrNull()
            if (existing == null) {
                showNote("No trust with that device yet — send something first")
                return
            }
            runCatching { trustedDevices?.setPolicy(deviceId, next) }
        }
        updateState { it.copy(devicePolicies = it.devicePolicies + (deviceId to next)) }
        showNote(
            when (next) {
                TrustPolicy.ASK -> "Volverá a preguntarte antes de aceptar"
                TrustPolicy.AUTO -> "Aceptará sus archivos sin preguntar"
                TrustPolicy.SILENT -> "Modo silencioso: recibe todo sin avisar"
            },
        )
    }

    /**
     * "Más tarde": la conexión queda abierta hasta que decidas o venza la
     * ventana (2 min). El diálogo se reemplaza por un banner con cuenta atrás.
     */
    private fun deferApproval() {
        val pending = state.value.incoming as? IncomingUi.AwaitingApproval ?: return
        approvalTimerJob?.cancel()
        updateState { it.copy(incoming = pending.copy(deferred = true)) }
        showNote("\"${pending.fileName}\" on hold — you have 2 minutes to decide")
        approvalTimerJob = viewModelScope.launch {
            delay((pending.expiresAtMillis - System.currentTimeMillis()).coerceAtLeast(0))
            val stillPending = state.value.incoming as? IncomingUi.AwaitingApproval ?: return@launch
            if (stillPending.transferId == pending.transferId) {
                runCatching { receiver.decideApproval(pending.transferId, false) }
                updateState { it.copy(incoming = null) }
                showNote("Time ran out for \"${pending.fileName}\" — ask the other side to send again")
            }
        }
    }

    /** Contenido del QR propio: identidad local + PIN actual + IP preferente. */
    fun pairingQrContent(): String {
        val payload = com.andyl.ignite.domain.model.PairingPayload(
            id = runCatching { deviceInfo.deviceId }.getOrDefault(""),
            name = runCatching { deviceInfo.deviceName }.getOrDefault("Ignite"),
            host = state.value.localIp,
            port = com.andyl.ignite.domain.model.TransferDefaults.PORT,
            pin = state.value.myPin.ifBlank { runCatching { pairingManager.getPin() }.getOrDefault("") },
        )
        return json.encodeToString(payload)
    }

    /**
     * Emparejamiento por QR (Fase 1d): escaneamos el código del otro, le
     * hablamos a su /pair con nuestro PIN y, si valida, AMBOS lados quedan
     * confiándose en AUTO — enviar y recibir sin preguntar jamás.
     */
    /**
     * Pausar/reactivar el receptor: al pausar bajamos el server HTTP y el
     * anuncio UDP, así desaparecemos de la lista del otro y no aceptamos nada.
     * Igual que "Receiving Off" de AirDrop.
     */
    private suspend fun toggleReceiver() {
        val controller = receiverController
        if (controller == null) {
            showNote("Could not change receiver state")
            return
        }
        if (state.value.receiverActive) {
            // Si hay una aprobación pendiente, la cancelamos para no colgar al emisor.
            (state.value.incoming as? IncomingUi.AwaitingApproval)?.let { pending ->
                runCatching { receiver.decideApproval(pending.transferId, false) }
            }
            updateState { it.copy(incoming = null) }
            if (controller.pause()) showNote("Paused — you won't receive anything until you resume")
            else showNote("Paused with errors — check log")
        } else {
            if (controller.resume()) showNote("Active again")
            else showNote("Resumed with errors — check log")
        }
    }

    private suspend fun pairFromQr(raw: String) {
        val client = httpClient ?: run {
            showNote("QR pairing is not available here")
            return
        }
        updateState { it.copy(showPairQrDialog = false) }
        val payload = runCatching { json.decodeFromString<com.andyl.ignite.domain.model.PairingPayload>(raw) }.getOrNull()
        if (payload == null || payload.id.isBlank() || payload.pin.length != 6) {
            showNote("That QR is not from Ignite")
            return
        }
        if (payload.id == deviceInfo.deviceId) {
            showNote("That's your own code! Scan the other machine's")
            return
        }
        val response = kotlinx.coroutines.withTimeoutOrNull(PAIR_TIMEOUT_MS) {
            runCatching {
                client.post("http://${payload.host}:${payload.port}/pair?pin=${payload.pin}") {
                    contentType(ContentType.Application.Json)
                    // Mandamos TAMBIÉN nuestro propio PIN: el otro lado lo guarda
                    // y puede enviarnos sin tipear nada (confianza simétrica).
                    setBody(
                        json.encodeToString(
                            mapOf(
                                "deviceId" to deviceInfo.deviceId,
                                "name" to deviceInfo.deviceName,
                                "pin" to state.value.myPin.ifBlank { runCatching { pairingManager.getPin() }.getOrDefault("") },
                            ),
                        ),
                    )
                }.bodyAsText()
            }.getOrNull()
        }
        if (response == null) {
            showNote("${payload.name} did not respond — make sure it's open and on the same network")
            return
        }
        val peer = runCatching { json.decodeFromString<com.andyl.ignite.domain.model.Beacon>(response) }.getOrNull()
        // Confianza mutua: guardo al otro (con SU pin para poder enviarle ya)
        runCatching {
            trustedDevices?.remember(
                deviceId = payload.id,
                name = peer?.deviceName ?: payload.name,
                host = payload.host,
                pin = payload.pin,
                policy = TrustPolicy.AUTO,
            )
        }
        updateState { state ->
            state.copy(
                trustedIds = state.trustedIds + payload.id,
                devicePolicies = state.devicePolicies + (payload.id to TrustPolicy.AUTO),
            )
        }
        showNote("Paired with ${peer?.deviceName ?: payload.name} — will send everything without asking")
    }

    private suspend fun connectManual() {        val ip = state.value.manualIp.trim()
        if (!isValidIp(ip)) {
            showNote("Invalid IP: $ip")
            return
        }
        // Validamos que haya un Ignite en esa IP antes de agregarlo (#4)
        val device = probeManualDevice(ip)
        if (device == null) {
            showNote("$ip did not respond — check the IP, that the app is open there and firewall (port ${com.andyl.ignite.domain.model.TransferDefaults.PORT})")
            return
        }
        val updated = (_devices.value.filterNot { it.id == device.id } + device).sortedBy { it.name.lowercase() }
        _devices.value = updated
        lastSeenByDevice[device.id] = System.currentTimeMillis()
        updateState { it.copy(devices = updated, selectedDevice = device, selectedDevices = it.selectedDevices + device, manualIp = "") }
        showNote("Connected to ${device.name} ($ip) — now enter its PIN and send")
    }

    private suspend fun probeManualDevice(ip: String): com.andyl.ignite.domain.model.Device? {
        val client = httpClient ?: return manualDevice(ip) // sin cliente (tests): comportamiento anterior
        return kotlinx.coroutines.withTimeoutOrNull(2_000) {
            runCatching {
                val body = client.get("http://$ip:${com.andyl.ignite.domain.model.TransferDefaults.PORT}/beacon").bodyAsText()
                val beacon = json.decodeFromString<com.andyl.ignite.domain.model.Beacon>(body)
                com.andyl.ignite.domain.model.Device(
                    id = beacon.deviceId,
                    name = beacon.deviceName,
                    host = ip,
                    port = beacon.port,
                )
            }.getOrNull()
        } ?: run { println("[Ignite][VM] probe a $ip no respondió /beacon en 2s"); null }
    }

    private fun manualDevice(ip: String) = com.andyl.ignite.domain.model.Device(
        id = "manual-$ip",
        name = "Manual ($ip)",
        host = ip,
        port = com.andyl.ignite.domain.model.TransferDefaults.PORT,
    )

    private fun isValidIp(ip: String): Boolean {
        if (ip.isBlank()) return false
        val ipv4 = ip.matches(Regex("""\d{1,3}(\.\d{1,3}){3}"""))
        val ipv6 = ip.contains(":")
        return ipv4 || ipv6
    }

    private fun rename(name: String) {
        val trimmed = name.trim()
        // Vacío = no romper nada: cerramos sin tocar el nombre actual.
        // (Antes rename("") borraba el nombre custom y volvía al default.)
        if (trimmed.isEmpty() || trimmed == deviceInfo.deviceName) {
            updateState { it.copy(showProfileDialog = false, showWelcome = false, deviceName = deviceInfo.deviceName) }
            return
        }
        runCatching { deviceInfo.rename(trimmed) }
        val current = deviceInfo.deviceName
        updateState { it.copy(deviceName = current, showProfileDialog = false, showWelcome = false) }
        showNote("Now visible as \"$current\"")
        runCatching { notifier.onIdle(current) }
    }

    private fun regeneratePin() {
        val newPin = pairingManager.regenerate()
        updateState { it.copy(myPin = newPin) }
        showNote("New PIN: $newPin")
    }

    private fun openFolder(path: String) {
        val opened = runCatching { revealInFileManager(path) }.getOrDefault(false)
        if (!opened) showNote("Your system cannot open the folder from the app")
    }

    private fun setDownloadDir(path: String?) {
        runCatching { storage.setReceiveDir(path) }
        val current = runCatching { storage.displayPath() }.getOrDefault("")
        updateState { it.copy(downloadPath = current) }
        showNote(if (path == null) "Downloads in default folder" else "Downloads in $current")
    }

    private fun refresh() {
        updateState { it.copy(isScanning = true, error = null) }
        viewModelScope.launch {
            discovery.stop()
            discovery.start()
        }
    }

    private fun addFile(file: PendingFile) {
        updateState {
            it.copy(
                pendingFiles = (it.pendingFiles + file).distinctBy { f -> f.path },
                sendOutcome = null,
            )
        }
    }

    /** Escaneo recursivo de carpeta: agrega todos los archivos con rutas relativas. */
    private fun onFolderSelected(folderPath: String) {
        viewModelScope.launch {
            val folder = java.io.File(folderPath)
            if (!folder.exists() || !folder.isDirectory) {
                showNote("Invalid folder: $folderPath")
                return@launch
            }
            val folderName = folder.name
            val files = mutableListOf<PendingFile>()
            withContext(Dispatchers.IO) {
                folder.walkTopDown().filter { it.isFile }.forEach { file ->
                    val relativePath = "$folderName/${file.relativeTo(folder).path}"
                    files.add(
                        PendingFile(
                            path = file.absolutePath,
                            name = file.name,
                            sizeBytes = file.length(),
                            relativePath = relativePath,
                        ),
                    )
                }
            }
            if (files.isEmpty()) {
                showNote("Folder \"$folderName\" is empty")
                return@launch
            }
            val totalSize = files.sumOf { it.sizeBytes }
            updateState {
                it.copy(
                    pendingFiles = (it.pendingFiles + files).distinctBy { f -> f.path },
                    sendOutcome = null,
                )
            }
            showNote("📁 ${files.size} files (${formatSize(totalSize)}) from \"$folderName\" queued")
        }
    }

    private fun send() {
        // #22 política de concurrencia v1: una sola sesión activa.
        if (state.value.sendSession != SendSession.Idle) {
            showNote("A transfer is already in progress — wait for it to finish or cancel it")
            return
        }
        val targets = state.value.selectedDevices.toList()
        if (targets.isEmpty()) return
        val files = state.value.pendingFiles
        if (files.isEmpty()) return
        val pin = state.value.targetPin
        if (pin.length != 6) {
            showNote("Enter the 6-digit PIN of the receiver")
            return
        }
        val queueTotalBytes = files.sumOf { it.sizeBytes }

        if (targets.size == 1) {
            sendSingle(targets.first(), files, pin, queueTotalBytes)
        } else {
            sendFanOut(targets, files, pin, queueTotalBytes)
        }
    }

    /** Envío single-target (flujo existente, sin cambios lógicos). */
    private fun sendSingle(
        target: Device,
        files: List<PendingFile>,
        pin: String,
        queueTotalBytes: Long,
    ) {
        updateState {
            it.copy(
                sendSession = SendSession.Preparing(target.name, files.size, queueTotalBytes),
                sendOutcome = null,
            )
        }

        sendJob = viewModelScope.launch {
            var failedFile: String? = null
            var failedError: TransferError? = null
            var cancelled = false
            var completedBytes = 0L
            var lastFileHash: String? = null

            for ((index, file) in files.withIndex()) {
                updateState {
                    it.copy(
                        sendSession = SendSession.Sending(
                            targetName = target.name,
                            fileIndex = index,
                            fileCount = files.size,
                            fileName = file.name,
                            fileProgress = 0f,
                            fileSentBytes = 0L,
                            fileTotalBytes = file.sizeBytes,
                            completedBytesBeforeCurrent = completedBytes,
                            totalBytes = queueTotalBytes,
                        ),
                    )
                }

                val record = Transfer(
                    id = 0,
                    fileName = file.name,
                    sizeBytes = file.sizeBytes,
                    direction = Transfer.Direction.SENT,
                    peerName = target.name,
                    peerHost = target.host,
                    status = Transfer.Status.IN_PROGRESS,
                    progress = 0f,
                    createdAt = System.currentTimeMillis(),
                )
                // Una sola fila por archivo: se guarda el id y todos los
                // updates (progreso, COMPLETED/FAILED/CANCELLED) reusan ese id.
                // Antes cada tick creaba una fila nueva → historial spammeado
                // y "fallidos" fantasma tras envíos OK.
                val recordId = repository.upsert(record)

                try {
                    var lastPersisted = 0f
                    val fileHash = sendFileWithRetry(target, file, pin) { progress ->
                        val sentBytes = (file.sizeBytes * progress).toLong()
                        updateState { s ->
                            val session = s.sendSession
                            if (session is SendSession.Sending && session.fileName == file.name) {
                                s.copy(
                                    sendSession = session.copy(
                                        fileProgress = progress,
                                        fileSentBytes = sentBytes,
                                    ),
                                )
                            } else {
                                s
                            }
                        }
                        if (progress - lastPersisted >= PROGRESS_PERSIST_STEP || progress >= 1f) {
                            lastPersisted = progress
                            repository.upsert(record.copy(id = recordId, progress = progress))
                        }
                        runCatching { notifier.onSending(file.name, progress, file.sizeBytes) }
                    }
                    repository.upsert(record.copy(id = recordId, status = Transfer.Status.COMPLETED, progress = 1f))
                    runCatching { notifier.onCompleted(file.name, isSending = true) }
                    completedBytes += file.sizeBytes
                    lastFileHash = fileHash
                } catch (e: kotlinx.coroutines.CancellationException) {
                    cancelled = true
                    repository.upsert(record.copy(id = recordId, status = Transfer.Status.CANCELLED))
                    runCatching { notifier.onFailed(file.name, "Cancelado por el usuario") }
                    break
                } catch (e: Exception) {
                    println("[Ignite][VM] envío falló «${file.name}» → ${target.host}: ${e::class.simpleName}: ${e.message}")
                    e.printStackTrace()
                    val error = TransferError.from(e)
                    repository.upsert(record.copy(id = recordId, status = Transfer.Status.FAILED))
                    failedFile = file.name
                    failedError = error
                    runCatching { notifier.onFailed(file.name, e.message) }
                    showNote(error.userMessage(target.name))
                    break
                }
            }

            updateState {
                it.copy(
                    sendSession = SendSession.Idle,
                    pendingFiles = if (cancelled) it.pendingFiles else emptyList(),
                )
            }
            if (!cancelled && failedFile == null) {
                val remembered = runCatching {
                    trustedDevices?.remember(target.id, target.name, target.host, pin)
                    true
                }.getOrDefault(false)
                if (remembered) {
                    updateState { it.copy(trustedIds = it.trustedIds + target.id, pinRememberedFor = target.name) }
                }
            }
            val outcome = when {
                cancelled -> SendOutcome(files.first().name, target.name, success = false, cancelled = true)
                failedFile == null -> SendOutcome(files.first().name, target.name, success = true, count = files.size, sha256 = lastFileHash)
                else -> SendOutcome(failedFile!!, target.name, success = false, count = 1, error = failedError)
            }
            if (!outcome.success && !outcome.cancelled) {
                println(
                    "[Ignite][ERROR] envío de '${outcome.fileName}' a ${target.name} (${target.host}) falló: " +
                        "error=${failedError?.let { it::class.simpleName } ?: "?"} detalle=${failedError?.detail ?: "sin detalle"}",
                )
            } else if (outcome.success) {
                println("[Ignite][VM] envío completado: ${files.size} archivo(s) → ${target.name} OK")
            }
            showOutcome(outcome)
            sendJob = null
        }
    }

    /** Fan-out 1→N: envío paralelo a múltiples targets, un archivo a la vez. */
    private fun sendFanOut(
        targets: List<Device>,
        files: List<PendingFile>,
        pin: String,
        queueTotalBytes: Long,
    ) {
        val targetNames = targets.joinToString { it.name }
        updateState {
            it.copy(
                sendSession = SendSession.Preparing(targetNames, files.size, queueTotalBytes),
                sendOutcome = null,
            )
        }

        sendJob = viewModelScope.launch {
            val allCompleted = mutableMapOf<String, FanOutTarget>()
            targets.forEach { allCompleted[it.id] = FanOutTarget(deviceName = it.name, totalBytes = queueTotalBytes) }
            var cancelled = false

            for ((index, file) in files.withIndex()) {
                if (cancelled) break

                updateState {
                    it.copy(
                        sendSession = SendSession.FanOutSending(
                            fileIndex = index,
                            fileCount = files.size,
                            fileName = file.name,
                            targets = allCompleted.toMap(),
                            totalBytes = queueTotalBytes,
                        ),
                    )
                }

                val deferreds = targets.map { target ->
                    async {
                        val record = Transfer(
                            id = 0,
                            fileName = file.name,
                            sizeBytes = file.sizeBytes,
                            direction = Transfer.Direction.SENT,
                            peerName = target.name,
                            peerHost = target.host,
                            status = Transfer.Status.IN_PROGRESS,
                            progress = 0f,
                            createdAt = System.currentTimeMillis(),
                        )
                        val recordId = repository.upsert(record)

                        try {
                            var lastPersisted = 0f
                            val fileHash = sendFileWithRetry(target, file, pin) { progress ->
                                val sentBytes = (file.sizeBytes * progress).toLong()
                                allCompleted[target.id] = allCompleted[target.id]!!.copy(
                                    progress = progress,
                                    sentBytes = sentBytes,
                                )
                                updateState { s ->
                                    val session = s.sendSession
                                    if (session is SendSession.FanOutSending && session.fileName == file.name) {
                                        s.copy(sendSession = session.copy(targets = allCompleted.toMap()))
                                    } else {
                                        s
                                    }
                                }
                                if (progress - lastPersisted >= PROGRESS_PERSIST_STEP || progress >= 1f) {
                                    lastPersisted = progress
                                    repository.upsert(record.copy(id = recordId, progress = progress))
                                }
                            }
                            repository.upsert(record.copy(id = recordId, status = Transfer.Status.COMPLETED, progress = 1f))
                            allCompleted[target.id] = allCompleted[target.id]!!.copy(
                                completed = true,
                                progress = 1f,
                                sentBytes = file.sizeBytes,
                            )
                            Result.success(fileHash)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            cancelled = true
                            repository.upsert(record.copy(id = recordId, status = Transfer.Status.CANCELLED))
                            throw e
                        } catch (e: Exception) {
                            val error = TransferError.from(e)
                            repository.upsert(record.copy(id = recordId, status = Transfer.Status.FAILED))
                            allCompleted[target.id] = allCompleted[target.id]!!.copy(
                                failed = true,
                                error = error.userMessage(target.name),
                            )
                            println("[Ignite][VM] fan-out falló «${file.name}» → ${target.name}: ${e.message}")
                            Result.failure(e)
                        }
                    }
                }

                try {
                    deferreds.awaitAll()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    cancelled = true
                    break
                }
            }

            updateState {
                it.copy(
                    sendSession = SendSession.Idle,
                    pendingFiles = if (cancelled) it.pendingFiles else emptyList(),
                )
            }

            val completedCount = allCompleted.values.count { it.completed }
            val failedCount = allCompleted.values.count { it.failed }
            val targetLabel = "${targets.size} dispositivos"

            targets.filter { allCompleted[it.id]?.completed == true }.forEach { target ->
                runCatching { trustedDevices?.remember(target.id, target.name, target.host, pin) }
            }

            val outcome = when {
                cancelled -> SendOutcome(files.first().name, targetLabel, success = false, cancelled = true)
                failedCount == 0 -> SendOutcome(files.first().name, targetLabel, success = true, count = files.size)
                else -> {
                    val failedTarget = allCompleted.values.firstOrNull { it.error != null }
                    SendOutcome(files.first().name, targetLabel, success = false, count = 1, error = failedTarget?.error?.let { TransferError.Unexpected(it) })
                }
            }
            showOutcome(outcome)
            sendJob = null
        }
    }

    /**
     * Envía un archivo reintentando automáticamente ante cortes de red.
     * Cada reintento consulta el offset remoto (queryOffset en KtorFileSender)
     * y retoma desde donde quedó, sin reenviar bytes.
     */
    private suspend fun sendFileWithRetry(
        target: Device,
        file: PendingFile,
        pin: String,
        onProgress: suspend (Float) -> Unit,
    ): String? {
        var lastException: Exception? = null
        repeat(MAX_SEND_ATTEMPTS) { attempt ->
            try {
                sender.send(target, file.path, file.name, file.sizeBytes, pin, file.relativePath).collect { onProgress(it) }
                return withContext(Dispatchers.IO) {
                    runCatching { com.andyl.ignite.data.network.sha256Transfer(file.path) }.getOrNull()
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                lastException = e
                val isLastAttempt = attempt == MAX_SEND_ATTEMPTS - 1
                // Reintentar no sirve ante PIN/rechazo/receptor ocupado (#26)
                val error = TransferError.from(e)
                val isUserError = error is TransferError.PinRejected || error is TransferError.Busy
                if (isUserError || isLastAttempt) throw e
                val backoffMs = RETRY_BACKOFF_MS[attempt]
                println("[Ignite][VM] reintento ${attempt + 1}/$MAX_SEND_ATTEMPTS de '${file.name}' en ${backoffMs}ms: ${e.message}")
                showNote(
                    "Se cortó el envío de «${file.name}» — reintentando (${attempt + 2}° intento, sigue desde donde quedó)…",
                )
                delay(backoffMs)
            }
        }
        return null
    }

    /** Feedback transitorio vía effect (#28): la UI decide cómo mostrarlo. */
    private fun showNote(text: String) {
        sendEffect(HomeEffect.ShowSnackbar(text))
    }

    private fun sendText() {
        val targets = state.value.selectedDevices.toList()
        if (targets.isEmpty()) return
        val text = state.value.textInput.trim()
        if (text.isBlank()) return
        val pin = state.value.targetPin
        if (pin.length != 6) {
            showNote("Enter the 6-digit PIN of the receiver")
            return
        }
        if (textSender == null) {
            showNote("Envío de texto no disponible")
            return
        }

        viewModelScope.launch {
            val names = targets.joinToString { it.name }
            showNote("Enviando mensaje a $names…")
            val results = targets.map { target ->
                async {
                    runCatching {
                        textSender.send(target, text, pin)
                        target.name
                    }
                }
            }.awaitAll()
            val ok = results.filter { it.isSuccess }.map { it.getOrNull()!! }
            val fail = results.filter { it.isFailure }
            if (ok.isNotEmpty()) {
                showNote("✅ Mensaje enviado a ${ok.joinToString()}")
            }
            if (fail.isNotEmpty()) {
                showNote("❌ Falló envío a ${fail.size} dispositivo(s)")
            }
            updateState { it.copy(textInput = "") }
        }
    }

    private var clipboardJob: kotlinx.coroutines.Job? = null

    private fun toggleClipboardSync() {
        val newState = !state.value.clipboardSyncEnabled
        updateState { it.copy(clipboardSyncEnabled = newState) }
        if (newState) {
            startClipboardSync()
            showNote("📋 Sincronización de clipboard activada")
        } else {
            stopClipboardSync()
            showNote("📋 Sincronización de clipboard desactivada")
        }
    }

    private fun startClipboardSync() {
        val monitor = clipboardMonitor ?: return
        monitor.start()
        clipboardJob = viewModelScope.launch {
            monitor.changes.collect { text ->
                // Don't echo back remote clipboard content
                if (text == state.value.lastRemoteClipboard) return@collect
                val target = state.value.selectedDevice
                val pin = state.value.targetPin
                if (target == null || pin.length != 6 || httpClient == null) return@collect
                // Send clipboard to paired device
                runCatching {
                    httpClient.post("http://${target.host}:${target.port}/clipboard") {
                        contentType(ContentType.Application.Json)
                        header("X-Ignite-Pin", pin)
                        header("X-Ignite-Device-Id", deviceInfo.deviceId)
                        header("X-Ignite-Device-Name", deviceInfo.deviceName)
                        setBody(kotlinx.serialization.json.Json.encodeToString(mapOf("content" to text)))
                    }
                    println("[Ignite][CLIP] clipboard enviado a ${target.name}: «${text.take(40)}»")
                }.onFailure { e ->
                    println("[Ignite][CLIP] envío clipboard falló: ${e.message}")
                }
            }
        }
    }

    private fun stopClipboardSync() {
        clipboardJob?.cancel()
        clipboardJob = null
        clipboardMonitor?.stop()
    }

    private fun showOutcome(outcome: SendOutcome) {
        outcomeJob?.cancel()
        updateState { it.copy(sendOutcome = outcome) }
        if (outcome.success) {
            val hashInfo = outcome.sha256?.let { " · SHA-256: ${it.take(16)}…" } ?: ""
            val countInfo = if (outcome.count > 1) "${outcome.count} archivos" else "«${outcome.fileName}»"
            showNote("✅ Enviado $countInfo a ${outcome.targetName}$hashInfo")
        }
        outcomeJob = viewModelScope.launch {
            delay(OUTCOME_DURATION_MS)
            updateState { s -> s.copy(sendOutcome = null) }
        }
    }

    private companion object {
        const val STALE_AFTER_MS = 7_000L
        const val PRUNE_INTERVAL_MS = 5_000L
        const val CONNECT_GRACE_MS = 8_000L
        const val OUTCOME_DURATION_MS = 5_000L
        const val MAX_RECENT = 4
        const val MAX_SEND_ATTEMPTS = 4
        const val PROGRESS_PERSIST_STEP = 0.05f

        /** Igual que el receptor: ventana total de "Más tarde". */
        const val APPROVAL_WINDOW_MS = 120_000L

        /** Polling de la miniatura mientras el diálogo está abierto. */
        const val PREVIEW_POLL_ATTEMPTS = 5
        const val PREVIEW_POLL_MS = 150L

        /** Timeout del handshake /pair. */
        const val PAIR_TIMEOUT_MS = 4_000L
        val RETRY_BACKOFF_MS = longArrayOf(1_500L, 3_000L, 6_000L)
    }
}
