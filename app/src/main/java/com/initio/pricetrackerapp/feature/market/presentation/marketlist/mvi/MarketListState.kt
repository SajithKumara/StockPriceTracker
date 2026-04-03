package com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi

import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel

sealed class MarketListState {
    data object Loading : MarketListState()

    data class Content(
        val symbols: List<MarketTickerModel>,
        val socketBaseUrl: String,
        val connectionStatus: MarketConnectionStatus,
        val isFeedRunning: Boolean,
    ) : MarketListState()
}
