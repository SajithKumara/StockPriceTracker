package com.initio.pricetrackerapp.feature.market.presentation.marketdetail.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.initio.pricetrackerapp.feature.market.domain.usecase.GetMarketSymbolUseCase
import com.initio.pricetrackerapp.feature.market.presentation.marketdetail.mvi.MarketDetailState
import com.initio.pricetrackerapp.navigation.MarketDetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.navigation.toRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MarketDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMarketSymbolUseCase: GetMarketSymbolUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow<MarketDetailState>(MarketDetailState.Loading)
    val state = _state.asStateFlow()

    private val symbol: String = savedStateHandle["symbol"]
        ?: savedStateHandle.toRoute<MarketDetailDestination>().symbol

    init {
        viewModelScope.launch {
            getMarketSymbolUseCase(symbol).collect { ticker ->
                ticker?.let {
                    _state.value = MarketDetailState.Content(
                        symbol = it,
                        description = "${it.companyName} is updated by the same websocket feed used on the overview screen.",
                    )
                }
            }
        }
    }
}
