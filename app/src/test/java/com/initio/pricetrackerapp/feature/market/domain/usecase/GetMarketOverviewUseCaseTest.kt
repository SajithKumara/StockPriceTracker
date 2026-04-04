package com.initio.pricetrackerapp.feature.market.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.testutil.FakeMarketRepository
import com.initio.pricetrackerapp.testutil.marketTicker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetMarketOverviewUseCaseTest {
    @Test
    fun `use case delegates overview state and actions to repository`() = runTest {
        val symbols = listOf(marketTicker("AAPL"), marketTicker("MSFT"))
        val repository = FakeMarketRepository(
            overviewFlow = MutableStateFlow(symbols),
            connectionStatusFlow = MutableStateFlow(MarketConnectionStatus.CONNECTED),
            feedRunningFlow = MutableStateFlow(true),
            socketBaseUrl = "wss://example.test/raw",
        )
        val useCase = GetMarketOverviewUseCase(repository)

        assertThat(useCase().first()).isEqualTo(symbols)
        assertThat(useCase.observeConnectionStatus().first()).isEqualTo(MarketConnectionStatus.CONNECTED)
        assertThat(useCase.observeFeedRunning().first()).isTrue()
        assertThat(useCase.getSocketBaseUrl()).isEqualTo("wss://example.test/raw")

        useCase.startFeed()
        useCase.stopFeed()

        assertThat(repository.startFeedCalls).isEqualTo(1)
        assertThat(repository.stopFeedCalls).isEqualTo(1)
    }
}
