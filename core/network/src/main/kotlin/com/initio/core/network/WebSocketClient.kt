package com.initio.core.network

interface WebSocketClient {
    fun open(
        url: String,
        onOpen: () -> Unit = {},
        onMessage: (String) -> Unit,
        onFailure: (Throwable) -> Unit,
    ): WebSocketSession
}
