package com.initio.pricetrackerapp.feature.market.domain.usecase

import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel
import com.initio.pricetrackerapp.feature.market.domain.repository.MarketRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMarketOverviewUseCase @Inject constructor(
    private val repository: MarketRepository,
) {
    operator fun invoke(): Flow<List<MarketTickerModel>> = repository.observeMarketOverview()
    fun observeConnectionStatus(): Flow<MarketConnectionStatus> = repository.observeConnectionStatus()
    fun observeFeedRunning(): Flow<Boolean> = repository.observeFeedRunning()
    fun startFeed() = repository.startFeed()
    fun stopFeed() = repository.stopFeed()

    fun getSocketBaseUrl(): String = repository.getSocketBaseUrl()
}
