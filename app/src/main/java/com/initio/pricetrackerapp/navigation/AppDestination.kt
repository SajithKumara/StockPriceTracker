package com.initio.pricetrackerapp.navigation

import kotlinx.serialization.Serializable

@Serializable
data object MarketListDestination

@Serializable
data class MarketDetailDestination(
    val symbol: String,
)
