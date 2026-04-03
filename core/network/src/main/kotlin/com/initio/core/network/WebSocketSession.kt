package com.initio.core.network

interface WebSocketSession {
    fun send(text: String): Boolean
    fun close()
}
