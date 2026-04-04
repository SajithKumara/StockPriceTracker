package com.initio.pricetrackerapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.navDeepLink
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.initio.pricetrackerapp.feature.market.presentation.marketdetail.ui.MarketDetailScreen
import com.initio.pricetrackerapp.feature.market.presentation.marketlist.ui.MarketListScreen

private const val STOCK_SYMBOL_DEEP_LINK = "stocks://symbol/{symbol}"

@Composable
fun PriceTrackerNavHost(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = MarketListDestination,
        modifier = modifier,
    ) {
        composable<MarketListDestination> {
            val viewModel = hiltViewModel<com.initio.pricetrackerapp.feature.market.presentation.marketlist.ui.MarketListViewModel>()
            MarketListScreen(
                viewModel = viewModel,
                onSymbolSelected = { symbol ->
                    navController.navigate(MarketDetailDestination(symbol))
                },
            )
        }

        composable<MarketDetailDestination>(
            deepLinks = listOf(
                navDeepLink<MarketDetailDestination>(basePath = "stocks://symbol"),
                navDeepLink { uriPattern = STOCK_SYMBOL_DEEP_LINK },
            ),
        ) { backStackEntry ->
            val viewModel = hiltViewModel<com.initio.pricetrackerapp.feature.market.presentation.marketdetail.ui.MarketDetailViewModel>(
                backStackEntry,
            )
            MarketDetailScreen(
                viewModel = viewModel,
                onBackClick = navController::popBackStack,
            )
        }
    }
}
