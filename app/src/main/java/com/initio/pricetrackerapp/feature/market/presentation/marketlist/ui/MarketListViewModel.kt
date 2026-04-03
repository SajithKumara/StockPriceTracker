package com.initio.pricetrackerapp.feature.market.presentation.marketlist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.feature.market.domain.usecase.GetMarketOverviewUseCase
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListEvent
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListIntent
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MarketListViewModel @Inject constructor(
    private val getMarketOverviewUseCase: GetMarketOverviewUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<MarketListState>(MarketListState.Loading)
    val state = _state.asStateFlow()

    private val _events = Channel<MarketListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        onIntent(MarketListIntent.ObserveFeed)
        onIntent(MarketListIntent.StartFeed)
    }

    fun onIntent(intent: MarketListIntent) {
        when (intent) {
            MarketListIntent.ObserveFeed -> observeFeed()
            MarketListIntent.StartFeed -> getMarketOverviewUseCase.startFeed()
            MarketListIntent.StopFeed -> getMarketOverviewUseCase.stopFeed()
            is MarketListIntent.OpenSymbol -> openSymbol(intent.symbol)
        }
    }

    private fun observeFeed() {
        viewModelScope.launch {
            combine(
                getMarketOverviewUseCase(),
                getMarketOverviewUseCase.observeConnectionStatus(),
                getMarketOverviewUseCase.observeFeedRunning(),
            ) { symbols, connectionStatus, isFeedRunning ->
                MarketListState.Content(
                    symbols = symbols,
                    socketBaseUrl = getMarketOverviewUseCase.getSocketBaseUrl(),
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                )
            }
                .catch {
                    _state.value = MarketListState.Content(
                        symbols = emptyList(),
                        socketBaseUrl = getMarketOverviewUseCase.getSocketBaseUrl(),
                        connectionStatus = MarketConnectionStatus.DISCONNECTED,
                        isFeedRunning = false,
                    )
                }
                .collect { content ->
                    _state.value = content
                }
        }
    }

    private fun openSymbol(symbol: String) {
        viewModelScope.launch {
            _events.send(MarketListEvent.NavigateToDetail(symbol))
        }
    }
}
