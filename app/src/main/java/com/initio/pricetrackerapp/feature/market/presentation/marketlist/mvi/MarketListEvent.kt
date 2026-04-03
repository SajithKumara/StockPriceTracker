package com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi

sealed interface MarketListEvent {
    data class NavigateToDetail(val symbol: String) : MarketListEvent
}
