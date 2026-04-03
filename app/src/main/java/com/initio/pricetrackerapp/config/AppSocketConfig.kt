package com.initio.pricetrackerapp.config

import com.initio.core.network.WebSocketConfig
import com.initio.pricetrackerapp.BuildConfig

object AppSocketConfig {
    val marketSocket = WebSocketConfig(
        baseUrl = BuildConfig.WS_BASE_URL,
        updateIntervalMillis = 2_000L,
    )
}
