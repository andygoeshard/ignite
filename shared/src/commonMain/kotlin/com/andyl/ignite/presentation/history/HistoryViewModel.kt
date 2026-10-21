package com.andyl.ignite.presentation.history

import androidx.lifecycle.viewModelScope
import com.andyl.ignite.domain.TransferRepository
import com.andyl.ignite.presentation.MviViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: TransferRepository,
) : MviViewModel<HistoryEvent, HistoryState, HistoryEffect>() {

    override fun initialState(): HistoryState = HistoryState()

    private var observeJob: kotlinx.coroutines.Job? = null

    init {
        observeTransfers()
    }

    private fun observeTransfers() {
        // #32: reintentar limpia el error previo y vuelve a observar.
        // Cancela el collector anterior: sin esto cada OnRefresh sumaba un
        // collector vivo más (leak) y el borrado parecía no reflejarse.
        observeJob?.cancel()
        updateState { it.copy(error = null, isLoading = true) }
        observeJob = repository.observeTransfers()
            .onEach { list ->
                // Blindaje anti-spam: si quedara alguna fila duplicada vieja
                // (misma firma, ids distintos), colapsa en UI a la mejor.
                updateState { it.copy(transfers = collapseDuplicates(list), isLoading = false, error = null) }
            }
            .catch { e ->
                updateState { it.copy(isLoading = false, error = e.message ?: "Failed to load history") }
            }
            .launchIn(viewModelScope)
    }

    override fun onEventImpl(event: HistoryEvent) {
        when (event) {
            HistoryEvent.OnRefresh -> observeTransfers()
            is HistoryEvent.OnDeleteTransfer -> deleteTransfer(event.id)
            HistoryEvent.OnClearHistory -> clearHistory()
        }
    }

    private fun deleteTransfer(id: Long) {
        viewModelScope.launch {
            runCatching { repository.delete(id) }
                .onSuccess { sendEffect(HistoryEffect.ShowSnackbar("Entry deleted")) }
                .onFailure { sendEffect(HistoryEffect.ShowSnackbar("Could not delete: ${it.message}")) }
        }
    }

    private fun clearHistory() {
        viewModelScope.launch {
            runCatching { repository.clearHistory() }
                .onSuccess { sendEffect(HistoryEffect.ShowSnackbar("History cleared")) }
                .onFailure { sendEffect(HistoryEffect.ShowSnackbar("Could not clear: ${it.message}")) }
        }
    }

    /**
     * Colapso en UI para historiales ya contaminados (varias filas por mismo
     * archivo y mismo createdAt): conserva COMPLETED > FAILED/CANCELLED >
     * INTERRUPTED > mayor progreso. Los datos nuevos ya llegan con 1 fila.
     */
    private fun collapseDuplicates(list: List<com.andyl.ignite.domain.model.Transfer>): List<com.andyl.ignite.domain.model.Transfer> {
        if (list.size < 2) return list
        val rank: (com.andyl.ignite.domain.model.Transfer.Status) -> Int = {
            when (it) {
                com.andyl.ignite.domain.model.Transfer.Status.COMPLETED -> 4
                com.andyl.ignite.domain.model.Transfer.Status.FAILED,
                com.andyl.ignite.domain.model.Transfer.Status.CANCELLED -> 3
                com.andyl.ignite.domain.model.Transfer.Status.INTERRUPTED -> 2
                else -> 1
            }
        }
        return list.groupBy { "${it.fileName}|${it.direction}|${it.peerHost}|${it.createdAt}" }
            .values.map { group ->
                group.maxWithOrNull(compareBy(rank@{ rank(it.status) }, { it.progress }, { it.id }))!!
            }
            .sortedByDescending { it.createdAt }
    }
}
