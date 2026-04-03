package com.initio.pricetrackerapp.feature.market.domain.usecase

import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel
import com.initio.pricetrackerapp.feature.market.domain.repository.MarketRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMarketSymbolUseCase @Inject constructor(
    private val repository: MarketRepository,
) {
    operator fun invoke(symbol: String): Flow<MarketTickerModel?> = repository.observeSymbol(symbol)
}
