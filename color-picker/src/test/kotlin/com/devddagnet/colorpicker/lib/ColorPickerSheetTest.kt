package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

class ColorPickerSheetTest : ColorPickerSheetTestBase() {

    /**
     * A second window takes no input until its first frame is committed, so the picking tap
     * right after opening would be dropped there. Robolectric records each platform dialog
     * shown, so none recorded means the picker opened in the host window.
     */
    @Test
    fun `Should open in the host window so the first tap already lands`() {
        setPicker()

        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
        assertThat(ShadowDialog.getLatestDialog()).isNull()
    }

    @Test
    fun `Should stay up through a tap on the sheet's own padding`() {
        var dismissed = false
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = {},
                onDismissRequest = { dismissed = true },
                colorPickerStrings = TEST_STRINGS,
            )
        }

        // The title stands in for the padding: a spot on the sheet with no handler of its own.
        composeContentTestRule.onNodeWithText(TEST_STRINGS.title)
            .performTouchInput { click(center) }

        assertThat(dismissed).isFalse()
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
    }

    @Test
    fun `Should dismiss without picking When Cancel is tapped`() {
        var dismissed = false
        var picked: Int? = null
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = { picked = it },
                onDismissRequest = { dismissed = true },
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onNodeWithText(TEST_STRINGS.cancel).performClick()

        composeContentTestRule.waitForIdle()
        assertThat(dismissed).isTrue()
        assertThat(picked).isNull()
    }

    @Test
    fun `Should dismiss on a tap outside the sheet`() {
        var dismissed = false
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = {},
                onDismissRequest = { dismissed = true },
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onRoot().performTouchInput { click(topLeft + Offset(5f, 5f)) }

        assertThat(dismissed).isTrue()
    }

    @Test
    fun `Should keep a changed hue While a shade is picked after it`() {
        var picked = 0
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = { picked = it },
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }

        // Hue to the middle of the track, away from red at either end.
        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue)
            .performTouchInput { swipe(start = centerLeft, end = center) }
        composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.colorFieldArea,
        )
            .performTouchInput { click(center) }
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()

        val hue = picked.toHsvColor().hue
        assertThat(hue)
            .describedAs("picked %08X keeps the moved hue", picked)
            .isBetween(60f, 300f)
    }

    @Test
    fun `Should keep the second hue through a second shade`() {
        var picked = 0
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = { picked = it },
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }
        val hue = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue)
        val colorFieldArea = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.colorFieldArea,
        )

        hue.performTouchInput { swipe(start = centerLeft, end = center) }
        colorFieldArea.performTouchInput { click(center) }
        hue.performTouchInput { swipe(start = center, end = percentOffset(0.8f, 0.5f)) }
        colorFieldArea.performTouchInput { click(percentOffset(0.3f, 0.7f)) }
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()

        assertThat(picked.toHsvColor().hue)
            .describedAs("picked %08X keeps the second hue", picked)
            .isBetween(250f, 340f)
    }

    @Test
    fun `Should keep the color being mixed When the screen is rebuilt`() {
        var picked = 0
        val stateRestorationTester = StateRestorationTester(composeContentTestRule)
        stateRestorationTester.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = { picked = it },
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue)
            .performTouchInput { swipe(start = centerLeft, end = center) }
        stateRestorationTester.emulateSavedInstanceStateRestore()
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()

        assertThat(picked.toHsvColor().hue)
            .describedAs("picked %08X keeps the hue moved before the rebuild", picked)
            .isBetween(60f, 300f)
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should hand back a recent color on one tap`() {
        var picked = 0
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                recentColors = listOf(TEAL, 0xFF123456.toInt()),
                onColorPick = { picked = it },
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.recent)[0]
            .performTouchInput { click(center) }
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()

        assertThat(picked).isEqualTo(TEAL)
    }

    @Test
    fun `Should report each change while the color is picked`() {
        val reported = mutableListOf<Int>()
        var picked = 0
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = { picked = it },
                onDismissRequest = {},
                onColorChange = { reported += it },
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue)
            .performTouchInput { swipe(start = centerLeft, end = center) }
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()

        assertThat(reported).isNotEmpty.doesNotContain(RED).doesNotHaveDuplicates()
        assertThat(reported.last()).isEqualTo(picked)
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should report a recent color on the tap that picks it`() {
        val reported = mutableListOf<Int>()
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                recentColors = listOf(TEAL),
                onColorPick = {},
                onDismissRequest = {},
                onColorChange = { reported += it },
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.recent)[0]
            .performTouchInput { click(center) }

        assertThat(reported).containsExactly(TEAL)
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should report nothing for a tap that leaves the color as it was`() {
        val reported = mutableListOf<Int>()
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = TEAL,
                recentColors = listOf(TEAL),
                onColorPick = {},
                onDismissRequest = {},
                onColorChange = { reported += it },
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.recent)[0]
            .performTouchInput { click(center) }

        assertThat(reported).isEmpty()
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    @Suppress("DEPRECATION")
    fun `Should still forward every behaviour Under the name it shipped with`() {
        val reported = mutableListOf<Int>()
        var picked = 0
        var isDismissed = false
        composeContentTestRule.setContent {
            ColorPickerDialog(
                initialColor = RED,
                onColorPick = { picked = it },
                onDismissRequest = { isDismissed = true },
                onColorChange = { reported += it },
                isAlphaAdjustable = false,
                recentColors = listOf(TEAL),
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.opacity,
        ).assertDoesNotExist()
        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.recent)[0]
            .performTouchInput { click(center) }
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()
        composeContentTestRule.onNodeWithText(TEST_STRINGS.cancel).performClick()

        assertThat(reported).containsExactly(TEAL)
        assertThat(picked).isEqualTo(TEAL)
        assertThat(isDismissed).isTrue()
    }

    /** Sampled away from both thumbs, and compared by hue, which a neutral backing behind the
     *  opacity track does not move. */
    @Test
    fun `Should tint the color field area and the opacity track with a hue picked after opening`() {
        setPicker()

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue)
            .performTouchInput { swipe(start = centerLeft, end = percentOffset(0.66f, 0.5f)) }
        composeContentTestRule.waitForIdle()

        val picked = hueOf(TEST_STRINGS.selected, 0.5f, 0.5f)
        assertThat(picked).describedAs("the hue picked").isBetween(180f, 300f)
        assertThat(hueOf(TEST_STRINGS.colorFieldArea, 0.8f, 0.2f))
            .describedAs("the color field area's tint").isCloseTo(picked, within(HUE_TOLERANCE))
        assertThat(hueOf(TEST_STRINGS.opacity, 0.6f, 0.5f))
            .describedAs("the opacity track's tint").isCloseTo(picked, within(HUE_TOLERANCE))
    }

    @Test
    fun `Should offer every recent beside the color being mixed`() {
        setPicker(recentColors = FOUR_RECENTS)

        composeContentTestRule.onAllNodesWithContentDescription(
            TEST_STRINGS.recent,
        ).assertCountEquals(4)
        composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.selected,
        ).assertIsDisplayed()
    }

    @Test
    fun `Should offer no recents While none have been picked`() {
        setPicker()

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.recent)
            .assertCountEquals(0)
    }
}

private const val RED = 0xFFFF0000.toInt()
private const val TEAL = 0xFF17A2B8.toInt()
private val THREE_RECENTS = listOf(TEAL, 0xFF8E4585.toInt(), 0xFFE0A100.toInt())
private val FOUR_RECENTS = THREE_RECENTS + 0xFF2E7D32.toInt()
private const val HUE_TOLERANCE = 6f
