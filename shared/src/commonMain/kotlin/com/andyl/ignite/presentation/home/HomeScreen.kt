package com.andyl.ignite.presentation.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import com.andyl.ignite.domain.TrustPolicy
import com.andyl.ignite.domain.model.Device
import com.andyl.ignite.presentation.format.formatSize
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import ignite.shared.generated.resources.Res
import ignite.shared.generated.resources.accept
import ignite.shared.generated.resources.add
import ignite.shared.generated.resources.add_another
import ignite.shared.generated.resources.cancelling_ellipsis
import ignite.shared.generated.resources.characters_count
import ignite.shared.generated.resources.choose_device
import ignite.shared.generated.resources.choose_one_or_more
import ignite.shared.generated.resources.clear
import ignite.shared.generated.resources.clipboard
import ignite.shared.generated.resources.connect
import ignite.shared.generated.resources.connect_via_ip
import ignite.shared.generated.resources.copy
import ignite.shared.generated.resources.devices
import ignite.shared.generated.resources.devices_selected
import ignite.shared.generated.resources.dismiss
import ignite.shared.generated.resources.drag_files_hint
import ignite.shared.generated.resources.enter_pin
import ignite.shared.generated.resources.file
import ignite.shared.generated.resources.files
import ignite.shared.generated.resources.files_count_total
import ignite.shared.generated.resources.folder
import ignite.shared.generated.resources.from_progress
import ignite.shared.generated.resources.ip_placeholder
import ignite.shared.generated.resources.many_interrupted
import ignite.shared.generated.resources.messages_received
import ignite.shared.generated.resources.needs_6_digits
import ignite.shared.generated.resources.no_devices_found
import ignite.shared.generated.resources.one_interrupted
import ignite.shared.generated.resources.open_folder
import ignite.shared.generated.resources.pair_via_qr
import ignite.shared.generated.resources.paste
import ignite.shared.generated.resources.pin_6_digits
import ignite.shared.generated.resources.pin_label
import ignite.shared.generated.resources.pin_placeholder_dashes
import ignite.shared.generated.resources.pin_remembered
import ignite.shared.generated.resources.preparing
import ignite.shared.generated.resources.preparing_send_to
import ignite.shared.generated.resources.recently_received
import ignite.shared.generated.resources.receiver_label
import ignite.shared.generated.resources.receiving_file
import ignite.shared.generated.resources.regenerate_pin
import ignite.shared.generated.resources.reject
import ignite.shared.generated.resources.remove_file
import ignite.shared.generated.resources.resend
import ignite.shared.generated.resources.retry
import ignite.shared.generated.resources.scan
import ignite.shared.generated.resources.search_again
import ignite.shared.generated.resources.searching_devices
import ignite.shared.generated.resources.select_a_file
import ignite.shared.generated.resources.send_to_many
import ignite.shared.generated.resources.send_to_one
import ignite.shared.generated.resources.sending_to_many
import ignite.shared.generated.resources.status_cancelling
import ignite.shared.generated.resources.status_completed
import ignite.shared.generated.resources.status_cancelled
import ignite.shared.generated.resources.status_error
import ignite.shared.generated.resources.status_fan_out
import ignite.shared.generated.resources.status_preparing
import ignite.shared.generated.resources.status_ready
import ignite.shared.generated.resources.status_sending
import ignite.shared.generated.resources.text_message
import ignite.shared.generated.resources.total_label
import ignite.shared.generated.resources.transmission
import ignite.shared.generated.resources.view_in_history
import ignite.shared.generated.resources.write_a_message
import ignite.shared.generated.resources.write_message_label
import ignite.shared.generated.resources.write_message_placeholder
import ignite.shared.generated.resources.cancel
import ignite.shared.generated.resources.deferred_banner_subtitle
import ignite.shared.generated.resources.deferred_banner_title
import ignite.shared.generated.resources.failed_to_send
import ignite.shared.generated.resources.file_counter
import ignite.shared.generated.resources.file_sent_to
import ignite.shared.generated.resources.files_sent_to
import ignite.shared.generated.resources.forget_device
import ignite.shared.generated.resources.interrupted_detail
import ignite.shared.generated.resources.not_selected
import ignite.shared.generated.resources.policy_auto
import ignite.shared.generated.resources.policy_desc_ask
import ignite.shared.generated.resources.policy_desc_auto
import ignite.shared.generated.resources.policy_desc_silent
import ignite.shared.generated.resources.policy_silent
import ignite.shared.generated.resources.needs_6_digits
import ignite.shared.generated.resources.pause_receiving
import ignite.shared.generated.resources.pin_6_digits
import ignite.shared.generated.resources.receiving_paused
import ignite.shared.generated.resources.ready_to_share
import ignite.shared.generated.resources.resume_receiving
import ignite.shared.generated.resources.selected
import ignite.shared.generated.resources.send_cancelled
import ignite.shared.generated.resources.send_text_to_many
import ignite.shared.generated.resources.send_text_to_one
import ignite.shared.generated.resources.sha256_prefix
import ignite.shared.generated.resources.to_target
import ignite.shared.generated.resources.visible_as
import ignite.shared.generated.resources.your_local_ip
import ignite.shared.generated.resources.sha256_prefix
import ignite.shared.generated.resources.to_target
import ignite.shared.generated.resources.file_counter
import kotlin.math.min

@Composable
fun HomeRoute(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    onPickFile: () -> Unit,
    onPickFolder: () -> Unit = {},
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
) {
    DroppableArea(onFiles = { files ->
        files.forEach { onEvent(HomeEvent.OnFileSelected(it)) }
    }) {
        HomeScreen(
            state = state,
            onEvent = onEvent,
            onPickFile = onPickFile,
            onPickFolder = onPickFolder,
            modifier = modifier,
            onNavigateToHistory = onNavigateToHistory,
        )
    }
}

@Composable
fun HomeScreen(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    onPickFile: () -> Unit,
    onPickFolder: () -> Unit = {},
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val compact = maxWidth < 720.dp
        val expanded = maxWidth >= 1200.dp
        // Sin scrolling en mediano/expandido; compacto o ventana muy baja scrollean
        val scrollable = compact || maxHeight < 460.dp
        // #30: una sola lectura por composición; desactiva spins/pulsos/slides
        val reduceMotion = remember { com.andyl.ignite.data.isReduceMotionEnabled() }
        // Escáner de QR (null en Desktop): un solo lanzador para toda la pantalla
        val qrScanner = rememberQrScannerLauncher { raw ->
            if (raw != null) onEvent(HomeEvent.OnQrScanned(raw))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Header(
                deviceName = state.deviceName,
                localIp = state.localIp,
                isScanning = state.isScanning,
                receiverActive = state.receiverActive,
                reduceMotion = reduceMotion,
                onRefresh = { onEvent(HomeEvent.OnRefresh) },
                onToggleActive = { onEvent(HomeEvent.OnToggleReceiverActive) },
            )

            if (state.interrupted.isNotEmpty()) {
                InterruptedBanner(
                    interrupted = state.interrupted,
                    onDismiss = { onEvent(HomeEvent.OnDismissInterrupted) },
                    onOpenHistory = onNavigateToHistory,
                )
            }

            // La aprobación modal vive en HomeEntry (diálogo). Acá queda:
            // - "Más tarde" → banner no modal con cuenta atrás
            // - Recepción en curso → tarjeta de progreso
            state.incoming?.let { incoming ->
                when (incoming) {
                    is IncomingUi.AwaitingApproval -> if (incoming.deferred) {
                        DeferredApprovalBanner(
                            approval = incoming,
                            onApprove = { onEvent(HomeEvent.OnApproveIncoming) },
                            onReject = { onEvent(HomeEvent.OnRejectIncoming) },
                        )
                    }
                    is IncomingUi.Receiving -> IncomingCard(incoming)
                }
            }

            if (!scrollable) {
                // Modo fijo: las columnas reparten la altura disponible y las listas flexan.
                // Jerarquía: transmisión al centro/frente, dispositivos como panel secundario.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                ) {
                    if (expanded) {
                        DevicesCard(
                            state = state,
                            onEvent = onEvent,
                            scanQr = qrScanner,
                            focusManualIp = true,
                            flexList = true,
                            modifier = Modifier.weight(1f),
                        )
                        TransferCard(
                            state = state,
                            onEvent = onEvent,
                            onPickFile = onPickFile,
                            onPickFolder = onPickFolder,
                            reduceMotion = reduceMotion,
                            modifier = Modifier.weight(1.15f),
                        )
                        ReceiveSection(state, onEvent, Modifier.weight(1f))
                    } else {
                        DevicesCard(
                            state = state,
                            onEvent = onEvent,
                            scanQr = qrScanner,
                            focusManualIp = true,
                            flexList = true,
                            modifier = Modifier.weight(1f),
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            TransferCard(
                                state = state,
                                onEvent = onEvent,
                                onPickFile = onPickFile,
                                onPickFolder = onPickFolder,
                                reduceMotion = reduceMotion,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.weight(1f))
                            ReceiveSection(state, onEvent, Modifier.fillMaxWidth())
                            ClipboardHistorySection(state, onEvent, Modifier.fillMaxWidth())
                        }
                    }
                }
            } else {
                // Compacto (<720dp): columna con scroll; lo importante primero:
                // la zona de transmisión encabeza la pantalla, los dispositivos van después.
                TransferCard(
                    state = state,
                    onEvent = onEvent,
                    onPickFile = onPickFile,
                    onPickFolder = onPickFolder,
                    reduceMotion = reduceMotion,
                    modifier = Modifier.fillMaxWidth(),
                )
                DevicesCard(
                    state = state,
                    onEvent = onEvent,
                            scanQr = qrScanner,
                    focusManualIp = false,
                    flexList = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                ReceiveSection(state, onEvent, Modifier.fillMaxWidth())
                ClipboardHistorySection(state, onEvent, Modifier.fillMaxWidth())
            }
        }
    }
}

/**
 * Panel secundario de dispositivos: lista compacta, conexión manual inline y
 * el propio PIN como chip en la cabecera. Sin radar: lo decorativo compite
 * con lo importante.
 */
@Composable
private fun DevicesCard(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    focusManualIp: Boolean = false,
    /** En modo fijo, la lista ocupa la altura restante. */
    flexList: Boolean = false,
    /** Lanzador del escáner de QR; null en plataformas sin cámara. */
    scanQr: (() -> Unit)? = null,
) {
    NeoCard(
        modifier = modifier,
        container = MaterialTheme.colorScheme.surfaceContainerLow,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
    ) {
        // Cabecera: etiqueta + spinner + mi PIN como chip regenerable
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(Res.string.devices), Icons.Default.Computer)
            Spacer(Modifier.width(6.dp))
            if (state.isScanning) {
                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
            }
            Spacer(Modifier.weight(1f))
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.pin_label, state.myPin.ifBlank { stringResource(Res.string.pin_placeholder_dashes) }),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(
                        onClick = { onEvent(HomeEvent.OnRegeneratePin) },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = stringResource(Res.string.regenerate_pin),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }

        // Contrato tri-state (#32): lista / ERROR+acción / LOADING / EMPTY+acción
        when {
            state.devices.isNotEmpty() -> {
                val listModifier =
                    // max obligatorio: dentro del scroll compacto, altura infinita crashea el LazyColumn
                    if (flexList) Modifier.weight(1f) else Modifier.heightIn(min = 96.dp, max = 260.dp)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = listModifier.fillMaxWidth(),
                ) {
                    items(state.devices, key = { it.id }) { device ->
                        val policy = state.devicePolicies[device.id] ?: TrustPolicy.ASK
                        DeviceRow(
                            device = device,
                            isSelected = device.id in state.selectedDevices.map { it.id }.toSet(),
                            isTrusted = device.id in state.trustedIds,
                            policy = policy,
                            onClick = { onEvent(HomeEvent.OnDeviceSelected(device)) },
                            onForget = { onEvent(HomeEvent.OnForgetDevice(device.id, device.name)) },
                            onCyclePolicy = { onEvent(HomeEvent.OnCycleDevicePolicy(device.id)) },
                        )
                    }
                }
            }
            state.error != null -> CompactMessage(
                text = state.error,
                actionText = stringResource(Res.string.retry),
                onAction = { onEvent(HomeEvent.OnRefresh) },
                isError = true,
            )
            else -> CompactMessage(
                text = if (state.isScanning) {
                    stringResource(Res.string.searching_devices)
                } else {
                    stringResource(Res.string.no_devices_found)
                },
                actionText = if (state.isScanning) null else stringResource(Res.string.search_again),
                onAction = if (state.isScanning) null else ({ onEvent(HomeEvent.OnRefresh) }),
                isError = false,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        ManualIpRow(
            value = state.manualIp,
            onValueChange = { onEvent(HomeEvent.OnManualIpChanged(it)) },
            onConnect = { onEvent(HomeEvent.OnManualConnect) },
            requestFocus = focusManualIp,
        )

        // Emparejamiento por QR: mostrar propio / escanear ajeno (donde haya cámara)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = { onEvent(HomeEvent.OnShowPairQr) },
                enabled = state.localIp.isNotBlank() && !state.isSendActive && state.receiverActive,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(Res.string.pair_via_qr), style = MaterialTheme.typography.labelLarge)
            }
            if (scanQr != null) {
                Button(
                    onClick = scanQr,
                    enabled = !state.isSendActive,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(Res.string.scan), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Mensaje compacto del tri-state con acción opcional. */
@Composable
private fun CompactMessage(
    text: String,
    actionText: String?,
    onAction: (() -> Unit)?,
    isError: Boolean,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionText != null && onAction != null) {
            TextButton(
                onClick = onAction,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
            ) {
                Text(actionText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Conexión manual inline: IP + Conectar, Enter dispara. */
@Composable
private fun ManualIpRow(
    value: String,
    onValueChange: (String) -> Unit,
    onConnect: () -> Unit,
    requestFocus: Boolean = false,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (requestFocus) runCatching { focusRequester.requestFocus() }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(stringResource(Res.string.connect_via_ip)) },
            placeholder = { Text(stringResource(Res.string.ip_placeholder)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                        onConnect()
                        true
                    } else {
                        false
                    }
                },
        )
        TextButton(onClick = onConnect, enabled = value.isNotBlank()) {
            Text(stringResource(Res.string.connect))
        }
    }
}

/**
 * Card héroe de transmisión: el estado de la sesión arriba (archivo + barra
 * neón), cola compacta, PIN destino y acciones. Un solo vistazo dice todo.
 */
@Composable
private fun TransferCard(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    onPickFile: () -> Unit,
    onPickFolder: () -> Unit = {},
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
) {
    val active = state.sendSession !is SendSession.Idle
    var showAddMenu by remember { mutableStateOf(false) }

    NeoCard(
        modifier = modifier,
        container = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        // Cabecera: etiqueta + chip de estado + cancelar cuando corresponde
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(Res.string.transmission), Icons.AutoMirrored.Filled.Send)
            Spacer(Modifier.width(8.dp))
            StatusChip(
                text = when (val s = state.sendSession) {
                    is SendSession.Preparing -> stringResource(Res.string.status_preparing)
                    is SendSession.Sending -> stringResource(Res.string.status_sending)
                    is SendSession.FanOutSending -> stringResource(Res.string.status_fan_out)
                    is SendSession.Cancelling -> stringResource(Res.string.status_cancelling)
                    SendSession.Idle -> when {
                        state.sendOutcome?.success == true -> stringResource(Res.string.status_completed)
                        state.sendOutcome?.cancelled == true -> stringResource(Res.string.status_cancelled)
                        state.sendOutcome != null -> stringResource(Res.string.status_error)
                        else -> stringResource(Res.string.status_ready)
                    }
                },
                color = when {
                    state.sendSession is SendSession.Cancelling -> MaterialTheme.colorScheme.error
                    state.sendOutcome != null && !state.sendOutcome.success && !state.sendOutcome.cancelled ->
                        MaterialTheme.colorScheme.error
                    active || state.sendOutcome?.success == true -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Spacer(Modifier.weight(1f))
            if (state.sendSession is SendSession.Sending ||
                state.sendSession is SendSession.FanOutSending ||
                state.sendSession is SendSession.Preparing
            ) {
                TextButton(onClick = { onEvent(HomeEvent.OnCancelSend) }) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        }

        // Zona héroe: progreso de una sesión activa (#24); con reduce-motion sólo fade (#30)
        if (active) {
            val phase = when (val s = state.sendSession) {
                is SendSession.Preparing -> 1
                is SendSession.Sending, is SendSession.FanOutSending -> 2
                is SendSession.Cancelling -> 3
                SendSession.Idle -> 0
            }
            AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(150)) togetherWith fadeOut(tween(90))
                    } else {
                        (fadeIn(tween(150)) + slideInVertically(tween(150)) { it / 8 }) togetherWith fadeOut(tween(90))
                    }
                },
                label = "send-hero",
                modifier = Modifier.fillMaxWidth(),
            ) { _ ->
                when (val session = state.sendSession) {
                    is SendSession.Sending -> HeroProgress(session, isCancelling = false)
                    is SendSession.FanOutSending -> FanOutProgress(session)
                    is SendSession.Cancelling -> {
                        when (val of = session.of) {
                            is SendSession.Sending -> HeroProgress(of, isCancelling = true)
                            is SendSession.FanOutSending -> FanOutProgress(of, isCancelling = true)
                            is SendSession.Preparing -> HeroPreparing(of.targetName)
                            SendSession.Idle, is SendSession.Cancelling -> {}
                        }
                    }
                    is SendSession.Preparing -> HeroPreparing(session.targetName)
                    SendSession.Idle -> {}
                }
            }
        }

        if (!active) {
            // Resultado del último envío (completo / error / cancelado)
            state.sendOutcome?.let { SendOutcomeRow(it) }

            // ── Sub-card: mensaje de texto ──
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TransmitSubCard(
                title = stringResource(Res.string.text_message),
                icon = Icons.AutoMirrored.Filled.Message,
            ) {
                OutlinedTextField(
                    value = state.textInput,
                    onValueChange = { onEvent(HomeEvent.OnTextInputChanged(it)) },
                    label = { Text(stringResource(Res.string.write_message_label)) },
                    placeholder = { Text(stringResource(Res.string.write_message_placeholder)) },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(Res.string.characters_count, state.textInput.length),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { onEvent(HomeEvent.OnSendText) },
                    enabled = state.canSendText && !active,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        when {
                            state.selectedDevices.isEmpty() -> stringResource(Res.string.choose_device)
                            state.textInput.isBlank() -> stringResource(Res.string.write_a_message)
                            state.targetPin.length != 6 -> stringResource(Res.string.enter_pin)
                            state.selectedDevices.size == 1 -> stringResource(Res.string.send_text_to_one, state.selectedDevices.first().name)
                            else -> stringResource(Res.string.send_text_to_many, state.selectedDevices.size)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // ── Sub-card: archivos ──
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TransmitSubCard(
                title = stringResource(Res.string.files),
                icon = Icons.Default.Folder,
            ) {
                if (state.pendingFiles.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.drag_files_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        state.pendingFiles.forEach { file ->
                            QueueRow(file = file, onClear = { onEvent(HomeEvent.OnFileCleared(file)) })
                        }
                        if (state.pendingFiles.size > 1) {
                            Text(
                                text = stringResource(Res.string.files_count_total, state.pendingFiles.size, formatSize(state.pendingFiles.sumOf { it.sizeBytes })),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { showAddMenu = true },
                            enabled = !active,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (state.pendingFiles.isEmpty()) stringResource(Res.string.add) else stringResource(Res.string.add_another))
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(
                            expanded = showAddMenu,
                            onDismissRequest = { showAddMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.file)) },
                                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                                onClick = {
                                    showAddMenu = false
                                    onPickFile()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.folder)) },
                                leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null) },
                                onClick = {
                                    showAddMenu = false
                                    onPickFolder()
                                },
                            )
                        }
                    }
                    Button(
                        onClick = { onEvent(HomeEvent.OnSendClick) },
                        enabled = state.canSend && !active,
                        modifier = Modifier.weight(1.4f),
                    ) {
                        Text(
                            when {
                                state.selectedDevices.isEmpty() -> stringResource(Res.string.choose_one_or_more)
                                state.pendingFiles.isEmpty() -> stringResource(Res.string.select_a_file)
                                state.targetPin.length != 6 -> stringResource(Res.string.enter_pin)
                                state.selectedDevices.size == 1 -> stringResource(Res.string.send_to_one, state.selectedDevices.first().name)
                                else -> stringResource(Res.string.send_to_many, state.selectedDevices.size)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // ── PIN del receptor, compacto ──
            if (state.selectedDevices.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = state.targetPin,
                        onValueChange = { onEvent(HomeEvent.OnTargetPinChanged(it)) },
                        placeholder = { Text(stringResource(Res.string.pin_6_digits)) },
                        isError = state.targetPin.isNotEmpty() && state.targetPin.length != 6,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                        modifier = Modifier.widthIn(min = 150.dp),
                    )
                    when {
                        state.targetPin.isNotEmpty() && state.targetPin.length != 6 ->
                            Text(
                                stringResource(Res.string.needs_6_digits),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        state.selectedDevices.size == 1 && state.pinRememberedFor == state.selectedDevices.first().name ->
                            Text(
                                stringResource(Res.string.pin_remembered, state.selectedDevices.first().name),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        state.selectedDevices.size == 1 ->
                            Text(
                                stringResource(Res.string.receiver_label, state.selectedDevices.first().name),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        else ->
                            Text(
                                stringResource(Res.string.devices_selected, state.selectedDevices.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                    }
                }
            }
        }
    }
}

/** Zona héroe durante un envío: archivo grande + barra neón + bytes. */
@Composable
private fun HeroProgress(session: SendSession.Sending, isCancelling: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = session.fileName.ifBlank { stringResource(Res.string.preparing) },
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = buildString {
                append(stringResource(Res.string.to_target, session.targetName))
                if (session.fileCount > 1) append(stringResource(Res.string.file_counter, session.fileIndex + 1, session.fileCount))
            },
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val preparing = session.fileTotalBytes <= 0L
        NeonProgressBar(
            progress = if (preparing) 0.04f else session.fileProgress,
            height = 14.dp,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${formatSize(session.fileSentBytes)} / ${formatSize(session.fileTotalBytes)}",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${(session.fileProgress * 100).toInt()}%",
                style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (session.fileCount > 1) {
            NeonProgressBar(progress = session.globalProgress, height = 6.dp)
            Text(
                text = stringResource(Res.string.total_label, formatSize(session.globalSentBytes), formatSize(session.totalBytes)),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (isCancelling) {
            Text(
                stringResource(Res.string.cancelling_ellipsis),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/** Progreso fan-out 1→N: barra por cada target con estado inline. */
@Composable
private fun FanOutProgress(session: SendSession.FanOutSending, isCancelling: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
            text = session.fileName.ifBlank { stringResource(Res.string.preparing) },
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(Res.string.sending_to_many, session.totalTargets, session.fileIndex + 1, session.fileCount),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        session.targets.values.forEach { target ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = when {
                        target.completed -> Icons.Default.CheckCircle
                        target.failed -> Icons.Default.Error
                        else -> Icons.Default.Computer
                    },
                    contentDescription = null,
                    tint = when {
                        target.completed -> MaterialTheme.colorScheme.primary
                        target.failed -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = target.deviceName,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.widthIn(min = 80.dp),
                )
                Spacer(Modifier.width(8.dp))
                NeonProgressBar(
                    progress = if (target.failed) 1f else target.progress,
                    height = 6.dp,
                    modifier = Modifier.weight(1f),
                    color = if (target.failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        target.completed -> "✓"
                        target.failed -> "✗"
                        else -> "${(target.progress * 100).toInt()}%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = when {
                        target.completed -> MaterialTheme.colorScheme.primary
                        target.failed -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.width(36.dp),
                )
            }
        }
        if (isCancelling) {
            Text(
                stringResource(Res.string.cancelling_ellipsis),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun HeroPreparing(targetName: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    ) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        Text(
            text = stringResource(Res.string.preparing_send_to, targetName),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Sub-panel de Transmisión: mini-card con título y contenido propio. */
@Composable
private fun TransmitSubCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionLabel(title, icon)
            content()
        }
    }
}

/** Ícono según el tipo de archivo (por extensión). */
private fun fileIcon(name: String): ImageVector = when {
    name.matches(IMG_REGEX) -> Icons.Default.Image
    name.matches(VIDEO_REGEX) -> Icons.Default.VideoFile
    name.matches(AUDIO_REGEX) -> Icons.Default.AudioFile
    name.matches(ARCHIVE_REGEX) -> Icons.Default.FolderZip
    name.matches(PDF_REGEX) -> Icons.Default.PictureAsPdf
    else -> Icons.Default.Description
}

private val IMG_REGEX = Regex(""".*\.(jpe?g|png|gif|webp|bmp|svg|avif|heic|tiff?)$""", RegexOption.IGNORE_CASE)
private val VIDEO_REGEX = Regex(""".*\.(mp4|mkv|avi|mov|webm|wmv|flv)$""", RegexOption.IGNORE_CASE)
private val AUDIO_REGEX = Regex(""".*\.(mp3|wav|ogg|flac|m4a|aac|opus)$""", RegexOption.IGNORE_CASE)
private val ARCHIVE_REGEX = Regex(""".*\.(zip|tar|gz|rar|7z|bz2|xz)$""", RegexOption.IGNORE_CASE)
private val PDF_REGEX = Regex(""".*\.pdf$""", RegexOption.IGNORE_CASE)

/** Fila compacta de la cola de archivos a enviar. */
@Composable
private fun QueueRow(file: PendingFile, onClear: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    ) {
        Icon(
            fileIcon(file.name),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = file.name,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = formatSize(file.sizeBytes),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        IconButton(onClick = onClear, modifier = Modifier.size(26.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = stringResource(Res.string.remove_file, file.name),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun ReceiveSection(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = state.recentReceived.isNotEmpty() || state.receivedTextMessages.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        modifier = modifier,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.recentReceived.isNotEmpty()) {
                RecentReceivedCard(
                    files = state.recentReceived,
                    onOpenFolder = { onEvent(HomeEvent.OnOpenReceivedFolder(it)) },
                )
            }
            if (state.receivedTextMessages.isNotEmpty()) {
                ReceivedTextsCard(
                    messages = state.receivedTextMessages,
                    onDismiss = { onEvent(HomeEvent.OnDismissTextMessage(it)) },
                    onEditResend = { onEvent(HomeEvent.OnEditTextMessage(it)) },
                )
            }
        }
    }
}

/** Historial de clipboard sincronizado (Fase 3). */
@Composable
private fun ClipboardHistorySection(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = state.clipboardHistory.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        modifier = modifier,
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp, end = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel(stringResource(Res.string.clipboard), Icons.Default.ContentPaste)
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = { onEvent(HomeEvent.OnClearClipboardHistory) },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text(stringResource(Res.string.clear), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(4.dp))
                state.clipboardHistory.take(5).forEachIndexed { index, item ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${item.sourceName} · ${item.sourceHost}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(
                                onClick = { onEvent(HomeEvent.OnPasteFromClipboardHistory(index)) },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Text(stringResource(Res.string.paste), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Card base del look cyberpunk: panel oscuro, borde tenue, esquinas cortadas. */
@Composable
private fun NeoCard(
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = container,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

/** Etiqueta de sección: mono, mayúsculas, tracking amplio. */
@Composable
private fun SectionLabel(
    text: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Chip de estado: cut-corner, texto mono en mayúsculas. */
@Composable
private fun StatusChip(text: String, color: Color) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = color.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/**
 * Barra de progreso neón: track oscuro, relleno degradado verde→cian y una
 * banda de brillo que recorre la parte llena mientras transfiere.
 */
@Composable
private fun NeonProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val outline = MaterialTheme.colorScheme.outlineVariant
    val fillStart = color
    val fillEnd = MaterialTheme.colorScheme.tertiary
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(240),
        label = "neon-fill",
    )
    val activeTransfer = progress in 0.001f..0.999f
    val sweep = if (activeTransfer) {
        val t by rememberInfiniteTransition(label = "neon-sweep").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
            label = "sweep-pos",
        )
        t
    } else {
        0f
    }
    Canvas(modifier.fillMaxWidth().height(height)) {
        val r = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = track, cornerRadius = r)
        drawRoundRect(color = outline, cornerRadius = r, style = Stroke(width = 1.dp.toPx()))
        val fillW = size.width * animated
        if (fillW > size.height / 2f) {
            clipRect(right = fillW) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(fillStart, fillEnd)),
                    cornerRadius = r,
                    size = androidx.compose.ui.geometry.Size(fillW, this.size.height),
                )
                if (animated < 0.999f) {
                    val bandX = sweep * this.size.width
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.40f), Color.Transparent),
                            startX = bandX - this.size.width * 0.05f,
                            endX = bandX + this.size.width * 0.05f,
                        ),
                        start = Offset(bandX, 2f),
                        end = Offset(bandX, this.size.height - 2f),
                        strokeWidth = 6f,
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(
    deviceName: String,
    localIp: String,
    isScanning: Boolean,
    receiverActive: Boolean,
    reduceMotion: Boolean,
    onRefresh: () -> Unit,
    onToggleActive: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (!receiverActive) {
                    Text(
                        text = stringResource(Res.string.receiving_paused),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = deviceName.ifBlank { "Ignite" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else if (deviceName.isNotBlank()) {
                    Text(
                        text = stringResource(Res.string.visible_as),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = deviceName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.ready_to_share),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            // Pausar/reactivar receptor (estilo "Receiving Off" de AirDrop)
            IconButton(onClick = onToggleActive) {
                Icon(
                    Icons.Default.PowerSettingsNew,
                    contentDescription = if (receiverActive) stringResource(Res.string.pause_receiving) else stringResource(Res.string.resume_receiving),
                    tint = if (receiverActive) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.error,
                )
            }
            IconButton(onClick = onRefresh) {
                if (isScanning && !reduceMotion) {
                    val spin = rememberInfiniteTransition(label = "refresh-spin")
                    val angle by spin.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
                        label = "refresh-angle",
                    )
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = stringResource(Res.string.search_again),
                        modifier = Modifier.rotate(angle),
                    )
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(Res.string.search_again))
                }
            }
        }
        if (localIp.isNotBlank()) {
            Text(
                text = stringResource(Res.string.your_local_ip, localIp),
                style = MaterialTheme.typography.labelSmall,
                // WCAG AA (#Fase 3): texto pequeño en onSurfaceVariant, no terciario
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun DeviceRow(
    device: Device,
    isSelected: Boolean,
    isTrusted: Boolean,
    policy: TrustPolicy,
    onClick: () -> Unit,
    onForget: () -> Unit,
    onCyclePolicy: () -> Unit,
) {
    val border = if (isSelected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outlineVariant
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress) // #31
                    onClick()
                },
            ),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription = if (isSelected) stringResource(Res.string.selected) else stringResource(Res.string.not_selected),
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Computer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (policy == TrustPolicy.ASK) device.host
                    else "${device.host} · ${policyLabel(policy)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (policy == TrustPolicy.ASK) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.tertiary,
                )
            }
            if (isTrusted) {
                IconButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCyclePolicy()
                }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = policyDescription(policy),
                        tint = when (policy) {
                            TrustPolicy.ASK -> MaterialTheme.colorScheme.tertiary
                            TrustPolicy.AUTO -> MaterialTheme.colorScheme.primary
                            TrustPolicy.SILENT -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onForget, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.VisibilityOff,
                        contentDescription = stringResource(Res.string.forget_device, device.name),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/** Etiqueta corta del modo de recepción, junto a la IP. */
@Composable
private fun policyLabel(policy: TrustPolicy): String = when (policy) {
    TrustPolicy.ASK -> ""
    TrustPolicy.AUTO -> stringResource(Res.string.policy_auto)
    TrustPolicy.SILENT -> stringResource(Res.string.policy_silent)
}

/** Accesibilidad del candado que rota la política. */
@Composable
private fun policyDescription(policy: TrustPolicy): String = when (policy) {
    TrustPolicy.ASK -> stringResource(Res.string.policy_desc_ask)
    TrustPolicy.AUTO -> stringResource(Res.string.policy_desc_auto)
    TrustPolicy.SILENT -> stringResource(Res.string.policy_desc_silent)
}

@Composable
private fun RecentReceivedCard(
    files: List<ReceivedFileUi>,
    onOpenFolder: (ReceivedFileUi) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp, end = 8.dp)) {
            Text(
                stringResource(Res.string.recently_received),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            files.take(3).forEach { file ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = file.fileName,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = formatSize(file.sizeBytes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        if (file.sha256 != null) {
                            val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                            Text(
                                text = stringResource(Res.string.sha256_prefix, file.sha256.take(16)),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.clickable {
                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(file.sha256))
                                },
                            )
                        }
                    }
                    IconButton(onClick = { onOpenFolder(file) }) {
                        Icon(
                            Icons.Default.Folder,
                            contentDescription = stringResource(Res.string.open_folder),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

/** Banner de mensajes de texto recibidos (Fase 3): copy, edit & resend, dismiss. */
@Composable
private fun ReceivedTextsCard(
    messages: List<TextMessageUi>,
    onDismiss: (Int) -> Unit,
    onEditResend: (String) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp, end = 8.dp)) {
            Text(
                stringResource(Res.string.messages_received),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            messages.take(5).forEachIndexed { index, msg ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${msg.senderName} · ${msg.senderHost}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(msg.text))
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Text(stringResource(Res.string.copy), style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { onEditResend(msg.text) },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Text(stringResource(Res.string.resend), style = MaterialTheme.typography.labelSmall)
                            }
                            TextButton(
                                onClick = { onDismiss(index) },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Text(stringResource(Res.string.dismiss), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tarjeta de progreso de recepción (#7): no modal, descartable. La
 * aprobación vive en el diálogo de HomeEntry / banner "Más tarde".
 */
@Composable
private fun IncomingCard(incoming: IncomingUi.Receiving) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                stringResource(Res.string.receiving_file, incoming.fileName),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.from_progress, incoming.peerName, formatSize(incoming.receivedBytes), formatSize(incoming.sizeBytes), (incoming.progress * 100).toInt()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(8.dp))
            NeonProgressBar(
                progress = incoming.progress,
                height = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Banner no modal para aprobaciones en "Más tarde": muestra cuenta atrás y
 * permite resolver sin volver a abrir el diálogo. La conexión sigue abierta
 * hasta decidir o vencer (2 min).
 */
@Composable
private fun DeferredApprovalBanner(
    approval: IncomingUi.AwaitingApproval,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    // Cuenta atrás visual-local: ticker de 1s derivado del expiresAt del estado
    val remainingSecs by produceState((approval.expiresAtMillis - System.currentTimeMillis()) / 1000) {
        while (true) {
            value = ((approval.expiresAtMillis - System.currentTimeMillis()) / 1000).coerceAtLeast(0)
            if (value <= 0L) break
            delay(1_000)
        }
    }
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                stringResource(Res.string.deferred_banner_title, approval.fileName, approval.peerName),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                stringResource(Res.string.deferred_banner_subtitle, formatSize(approval.sizeBytes), "${remainingSecs / 60}:${"%02d".format(remainingSecs % 60)}"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onApprove) { Text(stringResource(Res.string.accept)) }
                OutlinedButton(onClick = onReject) { Text(stringResource(Res.string.reject)) }
            }
        }
    }
}

@Composable
private fun SendOutcomeRow(outcome: SendOutcome) {
    val successColor = MaterialTheme.colorScheme.primary
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(outcome) {
        if (!outcome.cancelled) haptic.performHapticFeedback(HapticFeedbackType.LongPress) // #31
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (outcome.success) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = if (outcome.success) successColor else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = when {
                    outcome.cancelled -> stringResource(Res.string.send_cancelled)
                    outcome.success && outcome.count > 1 -> stringResource(Res.string.files_sent_to, outcome.count, outcome.targetName)
                    outcome.success -> stringResource(Res.string.file_sent_to, outcome.fileName, outcome.targetName)
                    else -> stringResource(Res.string.failed_to_send, outcome.fileName)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (outcome.success) successColor else MaterialTheme.colorScheme.error,
            )
            if (!outcome.success && !outcome.cancelled && outcome.error != null) {
                Text(
                    text = outcome.error.userMessage(outcome.targetName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** #27: aviso de transferencias que quedaron a mitad cuando se cerró la app. */
@Composable
private fun InterruptedBanner(
    interrupted: List<InterruptedTransferUi>,
    onDismiss: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)) {
            Text(
                text = if (interrupted.size == 1) {
                    stringResource(Res.string.one_interrupted)
                } else {
                    stringResource(Res.string.many_interrupted, interrupted.size)
                },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(Modifier.height(4.dp))
            val first = interrupted.first()
            val detail = if (interrupted.size == 1) {
                first
            } else {
                first.copy(fileName = "${first.fileName} +${interrupted.size - 1}")
            }
            Text(
                text = stringResource(Res.string.interrupted_detail, detail.fileName, detail.peerName, formatSize(detail.sizeBytes), formatSize((detail.sizeBytes * detail.progress).toLong())),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onDismiss) { Text(stringResource(Res.string.dismiss)) }
                TextButton(onClick = onOpenHistory) { Text(stringResource(Res.string.view_in_history)) }
            }
        }
    }
}
