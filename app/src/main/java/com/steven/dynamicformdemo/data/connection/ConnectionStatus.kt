package com.steven.dynamicformdemo.data.connection

enum class ConnectionStatus(
    val displayText: String
) {
    UNKNOWN("Unknown"),
    ONLINE("Online"),
    OFFLINE_CACHE("Offline Cache"),
    OFFLINE_NO_CACHE("Offline No Cache"),
    SYNCING("Syncing")
}