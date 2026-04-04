package com.initio.pricetrackerapp.testutil

import com.initio.core.network.WebSocketClient
import com.initio.core.network.WebSocketSession
import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel
import com.initio.pricetrackerapp.feature.market.domain.repository.MarketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeWebSocketSession : WebSocketSession {
    val sentMessages = mutableListOf<String>()
    var isClosed = false

    override fun send(text: String): Boolean {
        sentMessages += text
        return !isClosed
    }

    override fun close() {
        isClosed = true
    }
}

class FakeWebSocketClient : WebSocketClient {
    val session = FakeWebSocketSession()
    var openedUrl: String? = null
        private set
    private var onMessage: ((String) -> Unit)? = null
    private var onFailure: ((Throwable) -> Unit)? = null

    override fun open(
        url: String,
        onOpen: () -> Unit,
        onMessage: (String) -> Unit,
        onFailure: (Throwable) -> Unit,
    ): WebSocketSession {
        openedUrl = url
        this.onMessage = onMessage
        this.onFailure = onFailure
        onOpen()
        return session
    }

    fun emitMessage(payload: String) {
        onMessage?.invoke(payload)
    }

    fun emitFailure(throwable: Throwable = IllegalStateException("socket failed")) {
        onFailure?.invoke(throwable)
    }
}

class FakeMarketRepository(
    private val overviewFlow: Flow<List<MarketTickerModel>> = MutableStateFlow<List<MarketTickerModel>>(emptyList()).asStateFlow(),
    private val symbolFlowFactory: (String) -> Flow<MarketTickerModel?> = { MutableStateFlow<MarketTickerModel?>(null).asStateFlow() },
    private val connectionStatusFlow: Flow<MarketConnectionStatus> = MutableStateFlow(MarketConnectionStatus.DISCONNECTED).asStateFlow(),
    private val feedRunningFlow: Flow<Boolean> = MutableStateFlow(false).asStateFlow(),
    private val socketBaseUrl: String = "wss://ws.postman-echo.com/raw",
) : MarketRepository {
    var startFeedCalls = 0
        private set
    var stopFeedCalls = 0
        private set

    override fun observeMarketOverview(): Flow<List<MarketTickerModel>> = overviewFlow

    override fun observeSymbol(symbol: String): Flow<MarketTickerModel?> = symbolFlowFactory(symbol)

    override fun observeConnectionStatus(): Flow<MarketConnectionStatus> = connectionStatusFlow

    override fun observeFeedRunning(): Flow<Boolean> = feedRunningFlow

    override fun startFeed() {
        startFeedCalls += 1
    }

    override fun stopFeed() {
        stopFeedCalls += 1
    }

    override fun getSocketBaseUrl(): String = socketBaseUrl
}

fun marketTicker(
    symbol: String,
    companyName: String = "$symbol Inc",
    price: Double = 100.0,
    changePercent: Double = 1.0,
): MarketTickerModel {
    return MarketTickerModel(
        symbol = symbol,
        companyName = companyName,
        price = price,
        changePercent = changePercent,
    )
}
