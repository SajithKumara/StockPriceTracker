package com.initio.pricetrackerapp.feature.market.data.source.websocket

import com.initio.core.network.WebSocketClient
import com.initio.core.network.WebSocketSession
import com.initio.pricetrackerapp.config.AppSocketConfig
import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel
import kotlin.math.max
import kotlin.random.Random
import javax.inject.Inject

class MarketWebSocketDataSource @Inject constructor(
    private val webSocketClient: WebSocketClient,
) {
    fun connect(
        onOpen: () -> Unit,
        onMessage: (List<MarketTickerModel>) -> Unit,
        onFailure: (Throwable) -> Unit,
    ): WebSocketSession {
        return webSocketClient.open(
            url = AppSocketConfig.marketSocket.baseUrl,
            onOpen = onOpen,
            onMessage = { payload ->
                parsePayload(payload)?.let(onMessage)
            },
            onFailure = onFailure,
        )
    }

    fun seedSymbols(): List<MarketTickerModel> = baseSymbols()

    fun buildPayload(symbols: List<MarketTickerModel>): String {
        return symbols.joinToString(separator = ";") { symbol ->
            listOf(
                symbol.symbol,
                symbol.companyName,
                "%.2f".format(symbol.price),
                "%.2f".format(symbol.changePercent),
            ).joinToString(separator = "|")
        }
    }

    fun updateSymbols(current: List<MarketTickerModel>): List<MarketTickerModel> {
        return current.map { symbol ->
            val priceDeltaPercent = Random.nextDouble(-0.018, 0.018)
            val updatedPrice = max(1.0, symbol.price * (1 + priceDeltaPercent))
            val updatedChange = (symbol.changePercent + priceDeltaPercent * 100)
                .coerceIn(-9.99, 9.99)

            symbol.copy(
                price = updatedPrice,
                changePercent = updatedChange,
            )
        }
    }

    private fun parsePayload(payload: String): List<MarketTickerModel>? {
        if (payload.isBlank()) return null
        return payload.split(";")
            .mapNotNull { row ->
                val parts = row.split("|")
                if (parts.size != 4) return@mapNotNull null
                val price = parts[2].toDoubleOrNull() ?: return@mapNotNull null
                val changePercent = parts[3].toDoubleOrNull() ?: return@mapNotNull null
                MarketTickerModel(
                    symbol = parts[0],
                    companyName = parts[1],
                    price = price,
                    changePercent = changePercent,
                )
            }
            .ifEmpty { null }
    }

    private fun baseSymbols(): List<MarketTickerModel> {
        return listOf(
            MarketTickerModel("BKNG", "Booking Holdings", 3542.12, 1.42),
            MarketTickerModel("AZO", "AutoZone Inc", 2811.50, -0.65),
            MarketTickerModel("NVDA", "NVIDIA Corp", 875.28, 3.84),
            MarketTickerModel("GOOG", "Alphabet Inc", 142.12, 1.12),
            MarketTickerModel("MSFT", "Microsoft Corp", 415.50, -0.22),
            MarketTickerModel("AAPL", "Apple Inc", 182.50, 1.20),
            MarketTickerModel("NFLX", "Netflix Inc", 610.15, 2.45),
            MarketTickerModel("ADBE", "Adobe Inc", 492.30, -1.15),
            MarketTickerModel("META", "Meta Platforms", 485.58, 0.95),
            MarketTickerModel("AMZN", "Amazon.com Inc", 175.10, 0.42),
            MarketTickerModel("TSLA", "Tesla Inc", 162.50, -1.20),
            MarketTickerModel("BABA", "Alibaba Group", 72.30, 0.15),
            MarketTickerModel("AMD", "Advanced Micro Devices", 166.44, 2.13),
            MarketTickerModel("SHOP", "Shopify Inc", 77.92, -0.31),
            MarketTickerModel("CRM", "Salesforce Inc", 301.82, 0.67),
            MarketTickerModel("ORCL", "Oracle Corp", 128.46, 1.08),
            MarketTickerModel("INTC", "Intel Corp", 42.18, -0.74),
            MarketTickerModel("UBER", "Uber Technologies", 78.34, 1.91),
            MarketTickerModel("PYPL", "PayPal Holdings", 61.05, -0.58),
            MarketTickerModel("SONY", "Sony Group", 85.61, 0.88),
            MarketTickerModel("DIS", "Walt Disney Co", 109.42, -0.12),
            MarketTickerModel("SPOT", "Spotify Technology", 318.73, 1.54),
            MarketTickerModel("SNOW", "Snowflake Inc", 154.80, -1.34),
            MarketTickerModel("COIN", "Coinbase Global", 248.66, 4.21),
            MarketTickerModel("SQ", "Block Inc", 78.17, 0.59),
        )
    }
}
