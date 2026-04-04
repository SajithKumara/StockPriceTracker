package com.initio.pricetrackerapp.feature.market.data.repository

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.initio.pricetrackerapp.feature.market.data.source.websocket.MarketWebSocketDataSource
import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.testutil.FakeWebSocketClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withContext
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MarketRepositoryImplTest {
    private val webSocketClient = FakeWebSocketClient()
    private val dataSource = MarketWebSocketDataSource(webSocketClient)
    private val repository = MarketRepositoryImpl(dataSource)

    @Test
    fun `observeMarketOverview emits seeded symbols sorted by descending price`() = runTest {
        val symbols = repository.observeMarketOverview().first()

        assertThat(symbols).hasSize(25)
        assertThat(symbols).isEqualTo(symbols.sortedByDescending { it.price })
    }

    @Test
    fun `startFeed connects and applies websocket updates to symbol flows`() = runTest {
        repository.startFeed()

        withContext(Dispatchers.Default.limitedParallelism(1)) {
            withTimeout(1_000) {
                repository.observeConnectionStatus().first { it == MarketConnectionStatus.CONNECTED }
            }
        }

        val updatedPayload = dataSource.buildPayload(
            repository.observeSymbol("AAPL").first()!!.copy(
                price = 9999.99,
                changePercent = 4.25,
            )
        )

        val firstSymbolDeferred = async {
            repository.observeMarketOverview().first { it.first().symbol == "AAPL" }
        }

        webSocketClient.emitMessage(updatedPayload)

        val firstSymbolList = withContext(Dispatchers.Default.limitedParallelism(1)) {
            withTimeout(1_000) { firstSymbolDeferred.await() }
        }
        val updatedAapl = repository.observeSymbol("AAPL").first()

        assertThat(updatedAapl?.price).isEqualTo(9999.99)
        assertThat(updatedAapl?.changePercent).isEqualTo(4.25)
        assertThat(firstSymbolList.first().symbol).isEqualTo("AAPL")

        repository.stopFeed()
    }

    @Test
    fun `startFeed begins periodic socket sends for all symbols`() = runTest {
        repository.startFeed()

        withContext(Dispatchers.Default.limitedParallelism(1)) {
            withTimeout(3_500) {
                while (webSocketClient.session.sentMessages.size < 25) {
                    kotlinx.coroutines.delay(50)
                }
            }
        }

        assertThat(webSocketClient.session.sentMessages).hasSize(25)
        assertThat(webSocketClient.session.sentMessages.first()).contains("|")

        repository.stopFeed()
    }

    @Test
    fun `stopFeed resets flags and closes socket session`() = runTest {
        repository.startFeed()

        withContext(Dispatchers.Default.limitedParallelism(1)) {
            withTimeout(1_000) {
                repository.observeConnectionStatus().first { it == MarketConnectionStatus.CONNECTED }
            }
        }

        repository.stopFeed()

        repository.observeConnectionStatus().test {
            assertThat(awaitItem()).isEqualTo(MarketConnectionStatus.DISCONNECTED)
            cancelAndIgnoreRemainingEvents()
        }
        repository.observeFeedRunning().test {
            assertThat(awaitItem()).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
        assertThat(webSocketClient.session.isClosed).isTrue()
    }
}
