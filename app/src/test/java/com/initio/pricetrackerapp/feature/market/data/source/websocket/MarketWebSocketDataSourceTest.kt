package com.initio.pricetrackerapp.feature.market.data.source.websocket

import com.google.common.truth.Truth.assertThat
import com.initio.pricetrackerapp.testutil.FakeWebSocketClient
import com.initio.pricetrackerapp.testutil.marketTicker
import org.junit.Test

class MarketWebSocketDataSourceTest {
    private val webSocketClient = FakeWebSocketClient()
    private val dataSource = MarketWebSocketDataSource(webSocketClient)

    @Test
    fun `seedSymbols returns 25 seeded symbols`() {
        val symbols = dataSource.seedSymbols()

        assertThat(symbols).hasSize(25)
        assertThat(symbols.map { it.symbol }).contains("AAPL")
        assertThat(symbols.map { it.symbol }).contains("NVDA")
    }

    @Test
    fun `buildPayload and connect parse socket messages into market symbols`() {
        var receivedSymbol = marketTicker("NONE")

        dataSource.connect(
            onOpen = {},
            onMessage = { receivedSymbol = it },
            onFailure = {},
        )

        val payload = dataSource.buildPayload(
            marketTicker(
                symbol = "AAPL",
                companyName = "Apple Inc",
                price = 182.5,
                changePercent = 1.2,
            )
        )
        webSocketClient.emitMessage(payload)

        assertThat(receivedSymbol.symbol).isEqualTo("AAPL")
        assertThat(receivedSymbol.companyName).isEqualTo("Apple Inc")
        assertThat(receivedSymbol.price).isEqualTo(182.5)
        assertThat(receivedSymbol.changePercent).isEqualTo(1.2)
    }

    @Test
    fun `connect ignores invalid payloads`() {
        var callbackCount = 0

        dataSource.connect(
            onOpen = {},
            onMessage = { callbackCount += 1 },
            onFailure = {},
        )

        webSocketClient.emitMessage("")
        webSocketClient.emitMessage("AAPL|Apple Inc|oops|1.20")
        webSocketClient.emitMessage("bad|payload")

        assertThat(callbackCount).isEqualTo(0)
    }

    @Test
    fun `updateSymbol keeps price positive and change bounded`() {
        val updated = dataSource.updateSymbol(
            marketTicker(
                symbol = "AAPL",
                companyName = "Apple Inc",
                price = 182.5,
                changePercent = 9.8,
            )
        )

        assertThat(updated.price).isGreaterThan(0.0)
        assertThat(updated.changePercent).isAtMost(9.99)
        assertThat(updated.changePercent).isAtLeast(-9.99)
    }
}
