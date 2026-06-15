package com.steven.dynamicformdemo.data.connection

import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ConnectionStateHolder {

    private val _state = MutableStateFlow(ConnectionState())

    val state: StateFlow<ConnectionState> = _state.asStateFlow()

    fun markOnline(message: String = "Connected to backend.") {
        _state.value = ConnectionState(
            status = ConnectionStatus.ONLINE,
            message = message,
            lastUpdatedUtc = Instant.now().toString()
        )
    }

    fun markOfflineCache(message: String = "Backend unavailable. Using offline cache.") {
        _state.value = ConnectionState(
            status = ConnectionStatus.OFFLINE_CACHE,
            message = message,
            lastUpdatedUtc = Instant.now().toString()
        )
    }

    fun markOfflineNoCache(message: String = "Backend unavailable and no offline cache exists.") {
        _state.value = ConnectionState(
            status = ConnectionStatus.OFFLINE_NO_CACHE,
            message = message,
            lastUpdatedUtc = Instant.now().toString()
        )
    }

    fun markSyncing(message: String = "Syncing offline submissions.") {
        _state.value = ConnectionState(
            status = ConnectionStatus.SYNCING,
            message = message,
            lastUpdatedUtc = Instant.now().toString()
        )
    }
}