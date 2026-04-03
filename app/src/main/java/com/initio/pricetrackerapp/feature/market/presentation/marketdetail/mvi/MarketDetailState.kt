package com.initio.pricetrackerapp.feature.market.presentation.marketdetail.mvi

import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel

sealed class MarketDetailState {
    data object Loading : MarketDetailState()

    data class Content(
        val symbol: MarketTickerModel,
        val description: String,
    ) : MarketDetailState()
}
