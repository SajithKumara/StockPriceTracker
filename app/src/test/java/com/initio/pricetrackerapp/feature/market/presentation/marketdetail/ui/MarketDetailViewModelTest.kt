package com.initio.pricetrackerapp.feature.market.presentation.marketdetail.ui

import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.initio.pricetrackerapp.feature.market.domain.usecase.GetMarketSymbolUseCase
import com.initio.pricetrackerapp.feature.market.presentation.marketdetail.mvi.MarketDetailState
import com.initio.pricetrackerapp.testutil.FakeMarketRepository
import com.initio.pricetrackerapp.testutil.MainDispatcherRule
import com.initio.pricetrackerapp.testutil.marketTicker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MarketDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `detail view model exposes selected symbol content from shared stream`() = runTest {
        val aapl = marketTicker("AAPL", companyName = "Apple Inc", price = 182.5, changePercent = 1.2)
        val repository = FakeMarketRepository(
            symbolFlowFactory = { symbol ->
                MutableStateFlow(if (symbol == "AAPL") aapl else null)
            }
        )
        val viewModel = MarketDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf("symbol" to "AAPL")),
            getMarketSymbolUseCase = GetMarketSymbolUseCase(repository),
        )

        advanceUntilIdle()

        val state = viewModel.state.value as MarketDetailState.Content
        assertThat(state.symbol).isEqualTo(aapl)
        assertThat(state.description).contains("Apple Inc")
        assertThat(state.description).contains("websocket feed")
    }
}
