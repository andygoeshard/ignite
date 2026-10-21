package com.andyl.ignite.presentation.home
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.andyl.ignite.domain.TrustPolicy
import com.andyl.ignite.presentation.format.formatSize
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.jetbrains.compose.resources.stringResource
import ignite.shared.generated.resources.Res
import ignite.shared.generated.resources.accept
import ignite.shared.generated.resources.accept_always
import ignite.shared.generated.resources.accept_file_title
import ignite.shared.generated.resources.cancel
import ignite.shared.generated.resources.change_folder
import ignite.shared.generated.resources.choose_how_seen
import ignite.shared.generated.resources.close
import ignite.shared.generated.resources.default_folder
import ignite.shared.generated.resources.device_name_label
import ignite.shared.generated.resources.device_name_support
import ignite.shared.generated.resources.disable_clipboard_sync
import ignite.shared.generated.resources.downloads
import ignite.shared.generated.resources.done
import ignite.shared.generated.resources.enable_clipboard_sync
import ignite.shared.generated.resources.history_cd
import ignite.shared.generated.resources.if_later
import ignite.shared.generated.resources.later
import ignite.shared.generated.resources.later_btn
import ignite.shared.generated.resources.manual_pin
import ignite.shared.generated.resources.my_device_cd
import ignite.shared.generated.resources.my_device_title
import ignite.shared.generated.resources.nothing_saved
import ignite.shared.generated.resources.pair_qr_title
import ignite.shared.generated.resources.preview_of
import ignite.shared.generated.resources.qr_code_desc
import ignite.shared.generated.resources.qr_failed
import ignite.shared.generated.resources.save
import ignite.shared.generated.resources.scan_this_qr
import ignite.shared.generated.resources.start
import ignite.shared.generated.resources.wants_to_enter
import ignite.shared.generated.resources.welcome_title

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeEntry(onNavigateToHistory: () -> Unit) {
    val vm = koinViewModel<HomeViewModel>()
    val state by vm.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Effects one-shot (#28): los mensajes transitorios los muestra el Scaffold
    LaunchedEffect(vm) {
        vm.effect.collect { effect ->
            when (effect) {
                is HomeEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    val pickerLauncher = rememberFilePickerLauncher(
        mode = FileKitMode.Single,
        onResult = { file ->
            if (file != null) {
                scope.launch { vm.onEvent(HomeEvent.OnFileSelected(file.toPendingFile())) }
            }
        },
    )

    // Multiplataforma: FileKit en desktop, SAF (ACTION_OPEN_DOCUMENT_TREE) en Android.
    val directoryLauncher = rememberFolderPickerLauncher { location ->
        vm.onEvent(HomeEvent.OnDownloadDirPicked(location))
    }

    // Folder picker para enviar carpetas (Fase 3)
    val sendFolderLauncher = rememberFolderPickerLauncher { location ->
        if (location != null) {
            scope.launch { vm.onEvent(HomeEvent.OnFolderSelected(location)) }
        }
    }

    Scaffold(
        modifier = Modifier.onPreviewKeyEvent { e ->
            // Atajo desktop: Ctrl+O abre el selector de archivos
            if (e.isCtrlPressed && e.key == Key.O && e.type == KeyEventType.KeyUp) {
                pickerLauncher.launch()
                true
            } else {
                false
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        com.andyl.ignite.presentation.branding.FlameTraceMark(size = 44.dp, animate = false)
                        Spacer(Modifier.width(8.dp))
                        Text("Ignite", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { vm.onEvent(HomeEvent.OnToggleClipboardSync) }) {
                        Icon(
                            Icons.Default.ContentPaste,
                            contentDescription = if (state.clipboardSyncEnabled) stringResource(Res.string.disable_clipboard_sync) else stringResource(Res.string.enable_clipboard_sync),
                            tint = if (state.clipboardSyncEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { vm.onEvent(HomeEvent.OnProfileClick) }) {
                        Icon(Icons.Default.Person, contentDescription = stringResource(Res.string.my_device_cd))
                    }
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Default.History, contentDescription = stringResource(Res.string.history_cd))
                    }
                },
            )
        },
    ) { padding ->
        HomeRoute(
            state = state,
            onEvent = vm::onEvent,
            onPickFile = { pickerLauncher.launch() },
            onPickFolder = { sendFolderLauncher() },
            modifier = Modifier.padding(padding),
            onNavigateToHistory = onNavigateToHistory,
        )
    }

    if (state.showWelcome || state.showProfileDialog) {
        ProfileDialog(
            isWelcome = state.showWelcome,
            initialName = state.deviceName,
            downloadPath = state.downloadPath,
            canChooseDir = state.canChooseDownloadDir,
            onConfirm = { vm.onEvent(HomeEvent.OnRenameConfirm(it)) },
            onPickDirectory = { directoryLauncher() },
            onResetDirectory = { vm.onEvent(HomeEvent.OnDownloadDirPicked(null)) },
            onDismiss = { vm.onEvent(HomeEvent.OnDialogDismiss) },
        )
    }

    // QR de emparejamiento propio: escanealo desde el otro dispositivo.
    if (state.showPairQrDialog) {
        PairQrDialog(
            qrBitmap = remember(state.myPin, state.localIp) {
                runCatching { com.andyl.ignite.data.generateQr(vm.pairingQrContent()) }.getOrNull()
            },
            deviceName = state.deviceName,
            myPin = state.myPin,
            onDismiss = { vm.onEvent(HomeEvent.OnShowPairQr) },
        )
    }

    // Aprobación de archivos entrantes como diálogo modal: Aceptar / Cancelar / Más tarde.
    // "Más tarde" cierra el diálogo y deja un banner con cuenta atrás en la pantalla.
    (state.incoming as? IncomingUi.AwaitingApproval)?.takeIf { !it.deferred }?.let { approval ->
        val alreadyAuto = approval.peerDeviceId?.let { state.devicePolicies[it] } == TrustPolicy.AUTO
        IncomingApprovalDialog(
            approval = approval,
            onApprove = { vm.onEvent(HomeEvent.OnApproveIncoming) },
            onApproveAlways = approval.peerDeviceId?.takeIf { !alreadyAuto }?.let { id ->
                { vm.onEvent(HomeEvent.OnApproveIncomingAlways(id)) }
            },
            onReject = { vm.onEvent(HomeEvent.OnRejectIncoming) },
            onDefer = { vm.onEvent(HomeEvent.OnIncomingDeferred) },
        )
    }
}

@Composable
private fun IncomingApprovalDialog(
    approval: IncomingUi.AwaitingApproval,
    onApprove: () -> Unit,
    onApproveAlways: (() -> Unit)?,
    onReject: () -> Unit,
    onDefer: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = onDefer,
        title = { Text(stringResource(Res.string.accept_file_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val previewBitmap = approval.previewBytes?.let { bytes ->
                    remember(bytes) { com.andyl.ignite.data.decodePreview(bytes) }
                }
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = stringResource(Res.string.preview_of, approval.fileName),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .heightIn(max = 180.dp)
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium),
                    )
                } else {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp),
                    )
                }
                Text(stringResource(Res.string.wants_to_enter, approval.fileName, approval.peerName))
                Text(
                    stringResource(Res.string.nothing_saved, formatSize(approval.sizeBytes)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(Res.string.if_later),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress) // #31
                    onApprove()
                },
            ) { Text(stringResource(Res.string.accept)) }
        },
        dismissButton = {
            Column(horizontalAlignment = Alignment.End) {
                if (onApproveAlways != null) {
                    TextButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onApproveAlways()
                    }) { Text(stringResource(Res.string.accept_always)) }
                }
                TextButton(onClick = onDefer) { Text(stringResource(Res.string.later)) }
                TextButton(onClick = onReject) { Text(stringResource(Res.string.cancel)) }
            }
        },
    )
}

@Composable
private fun PairQrDialog(
    qrBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    deviceName: String,
    myPin: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.pair_qr_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap,
                        contentDescription = stringResource(Res.string.qr_code_desc),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(stringResource(Res.string.scan_this_qr))
                    // El PIN viaja dentro del QR, pero mostrarlo sirve para emparejar a mano
                    Text(
                        stringResource(Res.string.manual_pin, myPin),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(stringResource(Res.string.qr_failed, myPin))
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text(stringResource(Res.string.done)) }
        },
    )
}

@Composable
private fun ProfileDialog(
    isWelcome: Boolean,
    initialName: String,
    downloadPath: String,
    canChooseDir: Boolean,
    onConfirm: (String) -> Unit,
    onPickDirectory: () -> Unit,
    onResetDirectory: () -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                com.andyl.ignite.presentation.branding.FlameTraceMark(size = 96.dp, animate = false)
                Spacer(Modifier.height(8.dp))
                Text(
                    if (isWelcome) stringResource(Res.string.welcome_title) else stringResource(Res.string.my_device_title),
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isWelcome) {
                    Text(stringResource(Res.string.choose_how_seen))
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text(stringResource(Res.string.device_name_label)) },
                    supportingText = { Text(stringResource(Res.string.device_name_support)) },
                )

                if (canChooseDir && !isWelcome) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = androidx.compose.foundation.shape.CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            ) {
                                Icon(
                                    Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(22.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(Res.string.downloads),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = downloadPath,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                            TextButton(onClick = onResetDirectory) { Text(stringResource(Res.string.default_folder)) }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onPickDirectory,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(Res.string.change_folder))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(text) }) {
                Text(if (isWelcome) stringResource(Res.string.start) else stringResource(Res.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isWelcome) stringResource(Res.string.later_btn) else stringResource(Res.string.close)) }
        },
    )
}
