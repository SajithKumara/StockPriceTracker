package com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi

sealed interface MarketListIntent {
    data object ObserveFeed : MarketListIntent
    data object StartFeed : MarketListIntent
    data object StopFeed : MarketListIntent
    data class OpenSymbol(val symbol: String) : MarketListIntent
}
