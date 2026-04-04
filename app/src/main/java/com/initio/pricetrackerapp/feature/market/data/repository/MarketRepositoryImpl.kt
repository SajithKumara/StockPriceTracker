package com.initio.pricetrackerapp.feature.market.data.repository

import com.initio.core.network.WebSocketSession
import com.initio.pricetrackerapp.config.AppSocketConfig
import com.initio.pricetrackerapp.feature.market.data.source.websocket.MarketWebSocketDataSource
import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel
import com.initio.pricetrackerapp.feature.market.domain.repository.MarketRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketRepositoryImpl @Inject constructor(
    private val webSocketDataSource: MarketWebSocketDataSource,
) : MarketRepository {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val symbolsFlow = MutableStateFlow(
        webSocketDataSource.seedSymbols().sortedByDescending { it.price },
    )
    private val connectionStatusFlow = MutableStateFlow(MarketConnectionStatus.DISCONNECTED)
    private val feedRunningFlow = MutableStateFlow(false)

    private var feedJob: Job? = null
    private var session: WebSocketSession? = null

    override fun observeMarketOverview(): Flow<List<MarketTickerModel>> = symbolsFlow.asStateFlow()

    override fun observeSymbol(symbol: String): Flow<MarketTickerModel?> {
        return symbolsFlow.map { symbols -> symbols.firstOrNull { it.symbol == symbol } }
    }

    override fun observeConnectionStatus(): Flow<MarketConnectionStatus> = connectionStatusFlow.asStateFlow()

    override fun observeFeedRunning(): Flow<Boolean> = feedRunningFlow.asStateFlow()

    override fun startFeed() {
        if (feedJob != null) return

        feedRunningFlow.value = true
        connectionStatusFlow.value = MarketConnectionStatus.CONNECTING

        feedJob = repositoryScope.launch {
            session = webSocketDataSource.connect(
                onOpen = {
                    connectionStatusFlow.value = MarketConnectionStatus.CONNECTED
                },
                onMessage = { symbol ->
                    symbolsFlow.value = symbolsFlow.value
                        .map { current -> if (current.symbol == symbol.symbol) symbol else current }
                        .sortedByDescending { it.price }
                },
                onFailure = {
                    connectionStatusFlow.value = MarketConnectionStatus.DISCONNECTED
                },
            )

            while (isActive && feedRunningFlow.value) {
                delay(AppSocketConfig.marketSocket.updateIntervalMillis)
                symbolsFlow.value.forEach { currentSymbol ->
                    val nextSymbol = webSocketDataSource.updateSymbol(currentSymbol)
                    session?.send(webSocketDataSource.buildPayload(nextSymbol))
                }
            }
        }
    }

    override fun stopFeed() {
        feedRunningFlow.value = false
        connectionStatusFlow.value = MarketConnectionStatus.DISCONNECTED
        session?.close()
        session = null
        feedJob?.cancel()
        feedJob = null
    }

    override fun getSocketBaseUrl(): String = AppSocketConfig.marketSocket.baseUrl
}
