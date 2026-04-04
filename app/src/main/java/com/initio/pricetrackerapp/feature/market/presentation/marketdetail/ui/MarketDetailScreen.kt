package com.initio.pricetrackerapp.feature.market.presentation.marketdetail.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.initio.pricetrackerapp.feature.market.presentation.marketdetail.mvi.MarketDetailState
import com.initio.pricetrackerapp.ui.theme.AppBackground
import com.initio.pricetrackerapp.ui.theme.AppNegative
import com.initio.pricetrackerapp.ui.theme.AppPositive
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun MarketDetailScreen(
    viewModel: MarketDetailViewModel,
    onBackClick: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        color = AppBackground,
    ) {
        when (val currentState = state) {
            MarketDetailState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            is MarketDetailState.Content -> {
                MarketDetailContent(
                    state = currentState,
                    onBackClick = onBackClick,
                )
            }
        }
    }
}

@Composable
private fun MarketDetailContent(
    state: MarketDetailState.Content,
    onBackClick: () -> Unit,
) {
    val symbol = state.symbol
    val positive = symbol.changePercent >= 0
    val accent = if (positive) AppPositive else AppNegative
    val defaultPriceColor = MaterialTheme.colorScheme.onBackground
    var previousPrice by remember(symbol.symbol) { mutableStateOf<Double?>(null) }
    var priceColor by remember(symbol.symbol) { mutableStateOf(defaultPriceColor) }
    val openPrice = symbol.price * (1 - (symbol.changePercent / 100))
    val highPrice = maxOf(symbol.price, openPrice) * 1.01
    val lowPrice = minOf(symbol.price, openPrice) * 0.99
    val marketCap = formatMarketCap(symbol.price, symbol.symbol)
    val volume = "${(symbol.price * 296_000).roundToInt() / 1_000_000.0}M"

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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("detail_screen"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("detail_back"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text("Back")
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(accent, CircleShape),
                    )
                    Text(
                        text = symbol.symbol,
                        modifier = Modifier.testTag("detail_title"),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.size(64.dp))
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = symbol.companyName.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$${"%,.2f".format(symbol.price)}",
                    modifier = Modifier.testTag("detail_price"),
                    style = MaterialTheme.typography.displayMedium,
                    color = priceColor,
                    fontWeight = FontWeight.ExtraBold,
                )
                Surface(
                    color = accent.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = if (positive) {
                            "↑ ${"%.2f".format(symbol.changePercent)}% today"
                        } else {
                            "↓ ${"%.2f".format(abs(symbol.changePercent))}% today"
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        color = accent,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        item {
            Text(
                text = "Key Statistics",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Open", "$${"%,.2f".format(openPrice)}", Modifier.weight(1f))
                    StatCard("Day High", "$${"%,.2f".format(highPrice)}", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Day Low", "$${"%,.2f".format(lowPrice)}", Modifier.weight(1f))
                    StatCard("Mkt Cap", marketCap, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Volume", volume, Modifier.weight(1f))
                    StatCard("Trend", if (positive) "Bullish" else "Pullback", Modifier.weight(1f))
                }
            }
        }

        item {
            DetailSectionCard(title = "About ${symbol.companyName}", subtitle = null) {
                Text(
                    modifier = Modifier.testTag("detail_about_text"),
                    text = state.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    subtitle: String?,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                )
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                content()
            },
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private fun formatMarketCap(price: Double, symbol: String): String {
    val syntheticCap = price * (symbol.sumOf { it.code } * 1_000_000L)
    return when {
        syntheticCap >= 1_000_000_000_000 -> "${"%.2f".format(syntheticCap / 1_000_000_000_000)}T"
        syntheticCap >= 1_000_000_000 -> "${"%.2f".format(syntheticCap / 1_000_000_000)}B"
        else -> "${"%.2f".format(syntheticCap / 1_000_000)}M"
    }
}
