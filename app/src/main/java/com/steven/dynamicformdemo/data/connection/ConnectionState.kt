package com.steven.dynamicformdemo.data.connection

data class ConnectionState(
    val status: ConnectionStatus = ConnectionStatus.UNKNOWN,
    val message: String = "Backend connection has not been checked yet.",
    val lastUpdatedUtc: String? = null
)