package com.initio.pricetrackerapp.feature.market.domain.repository

import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel
import kotlinx.coroutines.flow.Flow

interface MarketRepository {
    fun observeMarketOverview(): Flow<List<MarketTickerModel>>
    fun observeSymbol(symbol: String): Flow<MarketTickerModel?>
    fun observeConnectionStatus(): Flow<MarketConnectionStatus>
    fun observeFeedRunning(): Flow<Boolean>
    fun startFeed()
    fun stopFeed()
    fun getSocketBaseUrl(): String
}
