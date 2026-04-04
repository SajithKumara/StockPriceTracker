package com.initio.pricetrackerapp.feature.market.presentation.marketlist.ui

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.feature.market.domain.usecase.GetMarketOverviewUseCase
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListEvent
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListIntent
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListState
import com.initio.pricetrackerapp.testutil.FakeMarketRepository
import com.initio.pricetrackerapp.testutil.MainDispatcherRule
import com.initio.pricetrackerapp.testutil.marketTicker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MarketListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `init starts feed and exposes combined content state`() = runTest {
        val symbols = listOf(marketTicker("AAPL", price = 182.5), marketTicker("MSFT", price = 415.5))
        val repository = FakeMarketRepository(
            overviewFlow = MutableStateFlow(symbols),
            connectionStatusFlow = MutableStateFlow(MarketConnectionStatus.CONNECTED),
            feedRunningFlow = MutableStateFlow(true),
            socketBaseUrl = "wss://ws.postman-echo.com/raw",
        )

        val viewModel = MarketListViewModel(GetMarketOverviewUseCase(repository))
        advanceUntilIdle()

        val state = viewModel.state.value as MarketListState.Content
        assertThat(state.symbols).isEqualTo(symbols)
        assertThat(state.connectionStatus).isEqualTo(MarketConnectionStatus.CONNECTED)
        assertThat(state.isFeedRunning).isTrue()
        assertThat(state.socketBaseUrl).isEqualTo("wss://ws.postman-echo.com/raw")
        assertThat(repository.startFeedCalls).isEqualTo(1)
    }

    @Test
    fun `stop intent delegates to use case`() = runTest {
        val repository = FakeMarketRepository()
        val viewModel = MarketListViewModel(GetMarketOverviewUseCase(repository))
        advanceUntilIdle()

        viewModel.onIntent(MarketListIntent.StopFeed)

        assertThat(repository.stopFeedCalls).isEqualTo(1)
    }

    @Test
    fun `open symbol intent emits navigation event`() = runTest {
        val repository = FakeMarketRepository()
        val viewModel = MarketListViewModel(GetMarketOverviewUseCase(repository))
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.onIntent(MarketListIntent.OpenSymbol("AAPL"))

            assertThat(awaitItem()).isEqualTo(MarketListEvent.NavigateToDetail("AAPL"))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `observe failure falls back to disconnected empty content`() = runTest {
        val repository = FakeMarketRepository(
            overviewFlow = flow { error("boom") },
            socketBaseUrl = "wss://ws.postman-echo.com/raw",
        )

        val viewModel = MarketListViewModel(GetMarketOverviewUseCase(repository))
        advanceUntilIdle()

        val state = viewModel.state.value as MarketListState.Content
        assertThat(state.symbols).isEmpty()
        assertThat(state.connectionStatus).isEqualTo(MarketConnectionStatus.DISCONNECTED)
        assertThat(state.isFeedRunning).isFalse()
    }
}
