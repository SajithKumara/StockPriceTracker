package com.initio.pricetrackerapp.feature.market.presentation.marketdetail.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.initio.pricetrackerapp.feature.market.presentation.marketdetail.mvi.MarketDetailState
import com.initio.pricetrackerapp.ui.theme.AppBackground
import com.initio.pricetrackerapp.ui.theme.AppNegative
import com.initio.pricetrackerapp.ui.theme.AppPositive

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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Button(
                        onClick = onBackClick,
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(text = "Back")
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = currentState.symbol.symbol,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = currentState.symbol.companyName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = "$${"%,.2f".format(currentState.symbol.price)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )

                    Text(
                        text = if (currentState.symbol.changePercent >= 0) {
                            "↑ ${"%.2f".format(currentState.symbol.changePercent)}%"
                        } else {
                            "↓ ${"%.2f".format(kotlin.math.abs(currentState.symbol.changePercent))}%"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (currentState.symbol.changePercent >= 0) AppPositive else AppNegative,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentState.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
