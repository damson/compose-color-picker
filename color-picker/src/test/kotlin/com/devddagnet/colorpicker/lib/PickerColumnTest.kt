package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The first two cases put more than one control ahead of the colour field area, which a
 * column that found it by position, as the second child, does not survive.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-normal-long-notround-any-420dpi-keyshidden-nonav")
class PickerColumnTest {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    @Test
    fun `Should square the tagged child Wherever it sits among the others`() {
        composeContentTestRule.setContent {
            PickerColumn(heightBudgetDp = BUDGET, smallestAreaDp = SMALLEST) {
                Fixed()
                Fixed()
                ColorFieldArea()
                Fixed()
            }
        }

        composeContentTestRule.onNodeWithTag(
            COLOR_FIELD_AREA,
        ).assertHeightIsEqualTo(BUDGET - FIXED * 3)
        composeContentTestRule.onNodeWithTag(
            COLOR_FIELD_AREA,
        ).assertWidthIsEqualTo(BUDGET - FIXED * 3)
    }

    @Test
    fun `Should keep the colour field area touchable When the others have spent the budget`() {
        composeContentTestRule.setContent {
            PickerColumn(heightBudgetDp = FIXED, smallestAreaDp = SMALLEST) {
                Fixed()
                Fixed()
                ColorFieldArea()
            }
        }

        composeContentTestRule.onNodeWithTag(COLOR_FIELD_AREA).assertHeightIsEqualTo(SMALLEST)
    }

    @Test
    fun `Should hold its last child at its foot When held taller than its children`() {
        composeContentTestRule.setContent {
            PickerColumn(
                heightBudgetDp = BUDGET,
                smallestAreaDp = SMALLEST,
                modifier = Modifier.height(TALL),
            ) {
                Fixed()
                ColorFieldArea()
                Box(modifier = Modifier.fillMaxWidth().height(FIXED).testTag(LAST))
            }
        }

        assertThat(
            composeContentTestRule.onNodeWithTag(LAST).getBoundsInRoot().bottom,
        ).isEqualTo(TALL)
    }

    @Composable
    private fun Fixed() = Box(modifier = Modifier.fillMaxWidth().height(FIXED))

    @Composable
    private fun ColorFieldArea() =
        Box(modifier = Modifier.layoutId(PICKER_COLOR_FIELD_AREA).testTag(COLOR_FIELD_AREA))
}

private const val COLOR_FIELD_AREA = "colorFieldArea"
private const val LAST = "last"
private val TALL = 800.dp
private val BUDGET = 400.dp
private val FIXED = 40.dp
private val SMALLEST = 48.dp
