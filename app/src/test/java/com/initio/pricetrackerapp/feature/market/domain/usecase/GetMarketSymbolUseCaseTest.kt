package com.initio.pricetrackerapp.feature.market.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.initio.pricetrackerapp.testutil.FakeMarketRepository
import com.initio.pricetrackerapp.testutil.marketTicker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetMarketSymbolUseCaseTest {
    @Test
    fun `use case delegates symbol lookups to repository`() = runTest {
        val aapl = marketTicker("AAPL", companyName = "Apple Inc", price = 182.5, changePercent = 1.2)
        val repository = FakeMarketRepository(
            symbolFlowFactory = { symbol ->
                MutableStateFlow(if (symbol == "AAPL") aapl else null)
            }
        )
        val useCase = GetMarketSymbolUseCase(repository)

        assertThat(useCase("AAPL").first()).isEqualTo(aapl)
        assertThat(useCase("MSFT").first()).isNull()
    }
}
