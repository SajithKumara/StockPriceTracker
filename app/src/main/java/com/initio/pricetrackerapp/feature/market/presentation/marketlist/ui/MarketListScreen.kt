package com.initio.pricetrackerapp.feature.market.presentation.marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.initio.pricetrackerapp.core.ui.ObserveAsEvents
import com.initio.pricetrackerapp.feature.market.domain.model.MarketConnectionStatus
import com.initio.pricetrackerapp.feature.market.domain.model.MarketTickerModel
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListEvent
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListIntent
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.mvi.MarketListState
import com.initio.pricetrackerapp.ui.theme.AppAccent
import com.initio.pricetrackerapp.ui.theme.AppBackground
import com.initio.pricetrackerapp.ui.theme.AppNegative
import com.initio.pricetrackerapp.ui.theme.AppNegativeContainer
import com.initio.pricetrackerapp.ui.theme.AppPositive
import com.initio.pricetrackerapp.ui.theme.AppPositiveContainer
import kotlinx.coroutines.delay

@Composable
fun MarketListScreen(
    viewModel: MarketListViewModel,
    onSymbolSelected: (String) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    ObserveAsEvents(events = viewModel.events) { event ->
        when (event) {
            is MarketListEvent.NavigateToDetail -> onSymbolSelected(event.symbol)
        }
    }

    when (val currentState = state) {
        MarketListState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppBackground),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        is MarketListState.Content -> {
            MarketListContent(
                state = currentState,
                onSymbolClick = { symbol ->
                    viewModel.onIntent(MarketListIntent.OpenSymbol(symbol))
                },
                onToggleFeedClick = {
                    viewModel.onIntent(
                        if (currentState.isFeedRunning) {
                            MarketListIntent.StopFeed
                        } else {
                            MarketListIntent.StartFeed
                        },
                    )
                },
            )
        }
    }
}

@Composable
private fun MarketListContent(
    state: MarketListState.Content,
    onSymbolClick: (String) -> Unit,
    onToggleFeedClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("feed_screen"),
        color = AppBackground,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .testTag("feed_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            // Stable entry point for Compose UI tests.
            // Keeps tests focused on behavior instead of tree structure.
            userScrollEnabled = true,
        ) {
            item {
                Column(modifier = Modifier.testTag("feed_header")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Market Overview",
                                modifier = Modifier.testTag("feed_title"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                            ConnectionStatusLabel(state.connectionStatus)
                        }
                        OutlinedButton(
                            onClick = onToggleFeedClick,
                            modifier = Modifier.testTag("feed_toggle"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(
                                text = if (state.isFeedRunning) "Stop Feed" else "Start Feed",
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.padding(top = 12.dp))
                    Text(
                        text = "Live price updates stream through the shared websocket feed every 2 seconds.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.padding(top = 14.dp))
                    Text(
                        text = state.socketBaseUrl,
                        modifier = Modifier
                            .testTag("feed_socket_url")
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        color = AppAccent,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            items(state.symbols, key = { it.symbol }) { symbol ->
                MarketTickerCard(
                    symbol = symbol,
                    onClick = { onSymbolClick(symbol.symbol) },
                )
            }
        }
    }
}

@Composable
private fun ConnectionStatusLabel(
    status: MarketConnectionStatus,
) {
    val color = when (status) {
        MarketConnectionStatus.CONNECTED -> AppPositive
        MarketConnectionStatus.CONNECTING -> AppAccent
        MarketConnectionStatus.DISCONNECTED -> AppNegative
    }
    val label = when (status) {
        MarketConnectionStatus.CONNECTED -> "Connected"
        MarketConnectionStatus.CONNECTING -> "Connecting"
        MarketConnectionStatus.DISCONNECTED -> "Disconnected"
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "●",
            color = color,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun MarketTickerCard(
    symbol: MarketTickerModel,
    onClick: () -> Unit,
) {
    val isPositive = symbol.changePercent >= 0
    val changeContainer = if (isPositive) AppPositiveContainer else AppNegativeContainer
    val changeText = if (isPositive) AppPositive else AppNegative
    val defaultPriceColor = MaterialTheme.colorScheme.onSurface
    var previousPrice by remember(symbol.symbol) { mutableStateOf<Double?>(null) }
    var priceColor by remember(symbol.symbol) { mutableStateOf(defaultPriceColor) }

    LaunchedEffect(symbol.price) {
        val oldPrice = previousPrice
        if (oldPrice != null) {
            priceColor = when {
                symbol.price > oldPrice -> AppPositive
                symbol.price < oldPrice -> AppNegative
                else -> defaultPriceColor
            }
            if (priceColor != defaultPriceColor) {
                delay(1_000)
                priceColor = defaultPriceColor
            }
        }
        previousPrice = symbol.price
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("symbol_card_${symbol.symbol}")
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = symbol.symbol,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = symbol.companyName.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "$${"%,.2f".format(symbol.price)}",
                modifier = Modifier.testTag("symbol_price_${symbol.symbol}"),
                style = MaterialTheme.typography.titleMedium,
                color = priceColor,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(changeContainer)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = if (isPositive) {
                        "↑ ${"%.2f".format(symbol.changePercent)}%"
                    } else {
                        "↓ ${"%.2f".format(kotlin.math.abs(symbol.changePercent))}%"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = changeText,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
