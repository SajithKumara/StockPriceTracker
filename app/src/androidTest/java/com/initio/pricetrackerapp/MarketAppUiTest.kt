package com.initio.pricetrackerapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import org.junit.Rule
import org.junit.Test

class MarketAppUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun feed_shows_core_elements() {
        composeRule.onNodeWithTag("feed_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("feed_title").assertTextEquals("Market Overview")
        composeRule.onNodeWithTag("feed_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("feed_socket_url").assertIsDisplayed()
        composeRule.onNodeWithTag("symbol_card_AAPL").assertIsDisplayed()
        composeRule.onNodeWithTag("symbol_card_NVDA").assertIsDisplayed()
    }

    @Test
    fun feed_toggle_starts_and_stops_feed() {
        composeRule.onNodeWithTag("feed_toggle").performClick()
        composeRule.onNodeWithText("Start Feed").assertIsDisplayed()

        composeRule.onNodeWithTag("feed_toggle").performClick()
        composeRule.onNodeWithText("Stop Feed").assertIsDisplayed()
    }

    @Test
    fun feed_is_scrollable_to_last_symbol() {
        composeRule.onNodeWithTag("feed_list")
            .performScrollToNode(hasText("SQ"))

        composeRule.onNodeWithTag("symbol_card_SQ").assertIsDisplayed()
    }

    @Test
    fun tapping_symbol_opens_detail_and_back_returns_to_feed() {
        composeRule.onNodeWithTag("symbol_card_AAPL").performClick()

        composeRule.onNodeWithTag("detail_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_title").assertTextEquals("AAPL")
        composeRule.onNodeWithTag("detail_price").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_about_text").assertIsDisplayed()

        composeRule.onNodeWithTag("detail_back").performClick()
        composeRule.onNodeWithTag("feed_screen").assertIsDisplayed()
    }
}
