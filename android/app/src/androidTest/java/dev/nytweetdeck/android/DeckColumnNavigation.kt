package dev.nytweetdeck.android

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey

/** Selects a deck column through the same control available when horizontal swiping is locked. */
internal fun ComposeContentTestRule.navigateToDeckColumn(columnId: String) {
    if (onAllNodesWithTag("locked-column-selector").fetchSemanticsNodes().isNotEmpty()) {
        val optionTag = "locked-column-select-$columnId"
        onNodeWithTag("locked-column-selector").performClick()
        onNodeWithTag(optionTag).performScrollTo().performClick()
    } else {
        onNodeWithTag("deck-columns").performScrollToKey(columnId)
    }
}
