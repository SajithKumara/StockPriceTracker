package com.initio.core.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class OkHttpWebSocketClient(
    private val client: OkHttpClient = OkHttpClient(),
) : WebSocketClient {

    override fun open(
        url: String,
        onOpen: () -> Unit,
        onMessage: (String) -> Unit,
        onFailure: (Throwable) -> Unit,
    ): WebSocketSession {
        val request = Request.Builder()
            .url(url)
            .build()

        val socket = client.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    onOpen()
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    onMessage(text)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    onFailure(t)
                }
            },
        )

        return object : WebSocketSession {
            override fun send(text: String): Boolean = socket.send(text)

            override fun close() {
                socket.close(1000, "Normal closure")
            }
        }
    }
}
