package com.andyl.ignite.domain

import com.andyl.ignite.domain.model.Transfer

/**
 * Persists the history of transfers.
 */
interface TransferRepository {
    fun observeTransfers(): kotlinx.coroutines.flow.Flow<List<Transfer>>
    /** Inserta o actualiza y devuelve el id persistido (hay que reusarlo en updates). */
    suspend fun upsert(transfer: Transfer): Long
    suspend fun delete(id: Long)
    suspend fun clearHistory()
}
