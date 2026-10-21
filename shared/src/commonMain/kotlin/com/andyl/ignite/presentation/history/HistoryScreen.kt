package com.andyl.ignite.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.andyl.ignite.domain.model.Transfer
import org.jetbrains.compose.resources.stringResource
import ignite.shared.generated.resources.Res
import ignite.shared.generated.resources.history
import ignite.shared.generated.resources.clear_history_cd
import ignite.shared.generated.resources.back
import ignite.shared.generated.resources.failed_load_history
import ignite.shared.generated.resources.retry
import ignite.shared.generated.resources.loading
import ignite.shared.generated.resources.no_transfers_yet
import ignite.shared.generated.resources.when_send_receive
import ignite.shared.generated.resources.clear_history_title
import ignite.shared.generated.resources.clear_history_text
import ignite.shared.generated.resources.clear
import ignite.shared.generated.resources.cancel
import ignite.shared.generated.resources.from_label
import ignite.shared.generated.resources.to_label
import ignite.shared.generated.resources.status_ok
import ignite.shared.generated.resources.status_error
import ignite.shared.generated.resources.status_cancelled
import ignite.shared.generated.resources.status_interrupted
import ignite.shared.generated.resources.status_queued
import ignite.shared.generated.resources.delete_from_history
import com.andyl.ignite.presentation.format.formatRelativeTime
import com.andyl.ignite.presentation.format.formatSize
import kotlinx.coroutines.delay

@Composable
fun HistoryScreen(
    state: HistoryState,
    onEvent: (HistoryEvent) -> Unit,
) {
    // Ticker compartido (#33): un solo reloj para todos los "hace X min".
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(60_000L)
            value = System.currentTimeMillis()
        }
    }
    var showClearConfirm by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(16.dp),
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.history),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            // Sin entradas no hay nada que borrar: botón deshabilitado.
            IconButton(onClick = { showClearConfirm = true }, enabled = state.transfers.isNotEmpty()) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.clear_history_cd))
            }
        }

        Spacer(Modifier.height(12.dp))

        if (state.transfers.isEmpty()) {
            // Contrato tri-state (#32): LOADING / EMPTY / ERROR con acción
            Column {
                when {
                    state.error != null -> {
                        Text(
                            text = stringResource(Res.string.failed_load_history, state.error ?: ""),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(Modifier.height(4.dp))
                        TextButton(onClick = { onEvent(HistoryEvent.OnRefresh) }) { Text(stringResource(Res.string.retry)) }
                    }
                    state.isLoading -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.loading),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = stringResource(Res.string.no_transfers_yet),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(Res.string.when_send_receive),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.transfers, key = { it.id }) { transfer ->
                    TransferRow(transfer, now, onDelete = { onEvent(HistoryEvent.OnDeleteTransfer(transfer.id)) })
                    HorizontalDivider()
                }
            }
        }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(stringResource(Res.string.clear_history_title)) },
            text = { Text(stringResource(Res.string.clear_history_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    onEvent(HistoryEvent.OnClearHistory)
                }) { Text(stringResource(Res.string.clear)) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text(stringResource(Res.string.cancel)) }
            },
        )
    }
}

@Composable
private fun TransferRow(transfer: Transfer, now: Long, onDelete: () -> Unit) {
    val isSent = transfer.direction == Transfer.Direction.SENT
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isSent) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = null,
                tint = if (isSent) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.tertiary,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transfer.fileName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${if (isSent) stringResource(Res.string.to_label) else stringResource(Res.string.from_label)} ${transfer.peerName} · ${formatSize(transfer.sizeBytes)} · ${formatRelativeTime(transfer.createdAt, now)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TransferStatusBadge(transfer)
            // Botoncito para borrar esta entrada del historial (el archivo no se toca)
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = stringResource(Res.string.delete_from_history),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        // Progreso en vivo dentro de la misma fila (ya no una fila por %).
        if (transfer.status == Transfer.Status.IN_PROGRESS) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { transfer.progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun TransferStatusBadge(transfer: Transfer) {
    val (label, color) = when (transfer.status) {
        Transfer.Status.COMPLETED -> stringResource(Res.string.status_ok) to MaterialTheme.colorScheme.primary
        Transfer.Status.FAILED -> stringResource(Res.string.status_error) to MaterialTheme.colorScheme.error
        Transfer.Status.CANCELLED -> stringResource(Res.string.status_cancelled) to MaterialTheme.colorScheme.onSurfaceVariant
        Transfer.Status.INTERRUPTED -> stringResource(Res.string.status_interrupted) to MaterialTheme.colorScheme.secondary
        Transfer.Status.IN_PROGRESS -> "${(transfer.progress * 100).toInt()}%" to MaterialTheme.colorScheme.tertiary
        Transfer.Status.QUEUED -> stringResource(Res.string.status_queued) to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = color.copy(alpha = 0.15f),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
