package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The swatches stand for a box that fills whatever width it is given, so its right edge
 *  is the room the line leaves it. */
@RunWith(RobolectricTestRunner::class)
class SwatchesBesideButtonsTest {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    @Test
    fun `Should seat the swatches a gap clear of the buttons on their line Where it leaves room`() {
        setLine(widthDp = 300.dp, buttonsWidthDp = 150.dp)

        val swatchesDpRect = composeContentTestRule.onNodeWithTag(SWATCHES).getBoundsInRoot()
        val buttonsDpRect = composeContentTestRule.onNodeWithTag(BUTTONS).getBoundsInRoot()
        assertThat(
            swatchesDpRect.top,
        ).describedAs("the swatches' top, on the buttons' line").isEqualTo(buttonsDpRect.top)
        assertThat(
            buttonsDpRect.left - swatchesDpRect.right,
        ).describedAs("the gap before the buttons").isEqualTo(GAP)
    }

    @Test
    fun `Should put the swatches on a line above the buttons Where the line leaves under one`() {
        setLine(widthDp = 200.dp, buttonsWidthDp = 150.dp)

        val swatchesDpRect = composeContentTestRule.onNodeWithTag(SWATCHES).getBoundsInRoot()
        val buttonsDpRect = composeContentTestRule.onNodeWithTag(BUTTONS).getBoundsInRoot()
        assertThat(swatchesDpRect.bottom).describedAs("the swatches' bottom, above the buttons")
            .isLessThanOrEqualTo(buttonsDpRect.top)
        assertThat(
            swatchesDpRect.right,
        ).describedAs("the swatches' width, the whole line").isEqualTo(200.dp)
    }

    private fun setLine(widthDp: Dp, buttonsWidthDp: Dp) = composeContentTestRule.setContent {
        SwatchesBesideButtons(gapDp = GAP, leastDp = SWATCH, modifier = Modifier.width(widthDp)) {
            Box(modifier = Modifier.fillMaxWidth().height(SWATCH).testTag(SWATCHES))
            Box(modifier = Modifier.size(buttonsWidthDp, SWATCH).testTag(BUTTONS))
        }
    }
}

private const val SWATCHES = "swatches"
private const val BUTTONS = "buttons"
private val SWATCH = 48.dp
private val GAP = 48.dp
