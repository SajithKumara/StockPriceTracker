package com.initio.pricetrackerapp.feature.market.domain.model

data class MarketTickerModel(
    val symbol: String,
    val companyName: String,
    val price: Double,
    val changePercent: Double,
)
