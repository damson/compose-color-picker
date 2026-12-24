package com.devddagnet.colorpicker.lib

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.robolectric.annotation.Config

/** A palette larger than any container has lines for, in each container the sheet takes: the
 *  field keeps its least side and the pick button stays whole inside the window. */
class PresetLayoutTest : ColorPickerSheetTestBase() {

    @Test
    @Config(qualifiers = "w411dp-h891dp-port")
    fun `Should keep the field and the buttons With forty presets in a bottom sheet`() =
        assertFieldAndButtonsKept()

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun `Should keep the field and the buttons With forty presets in an end sheet`() =
        assertFieldAndButtonsKept()

    @Test
    @Config(qualifiers = "w640dp-h800dp-port")
    fun `Should keep the field and the buttons With forty presets in a dialog`() =
        assertFieldAndButtonsKept()

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should keep the field and the buttons With forty presets in a side sheet`() =
        assertFieldAndButtonsKept()

    @Test
    @Config(qualifiers = "w673dp-h841dp-port")
    fun `Should keep the field and the buttons With forty presets on a fold's page`() =
        assertFieldAndButtonsKept(
            fold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true),
        )

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should keep the field and the buttons With forty presets in a popover`() =
        assertFieldAndButtonsKept(hasFinePointer = true)

    /** Tall enough for ten presets' lines at 760dp, not at 700dp: here they join the buttons. */
    @Test
    @Config(qualifiers = "w411dp-h700dp-port")
    fun `Should keep the field and the buttons With presets on the buttons' line in a mid-height window`() {
        assertFieldAndButtonsKept()

        val cancelDpRect = composeContentTestRule.onNodeWithText(TEST_STRINGS.cancel)
            .getBoundsInRoot()
        val presets = composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)
        val placed = presets.fetchSemanticsNodes().indices
            .filter { presets[it].fetchSemanticsNode().layoutInfo.isPlaced }
            .map { presets[it].getBoundsInRoot() }
        assertThat(placed).describedAs("the presets on the buttons' line").isNotEmpty
            .allMatch { it.bottom > cancelDpRect.top }
    }

    private fun assertFieldAndButtonsKept(
        fold: PickerFold? = null,
        hasFinePointer: Boolean = false,
    ) {
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = {},
                onDismissRequest = {},
                recentColors = listOf(TEAL),
                presetColors = FORTY_PRESETS,
                colorPickerStrings = TEST_STRINGS,
                pickerFold = fold,
                hasFinePointer = hasFinePointer,
            )
        }

        val fieldDpRect = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.colorFieldArea,
        ).getBoundsInRoot()
        assertThat(fieldDpRect.bottom - fieldDpRect.top).describedAs("the field's side")
            .isGreaterThanOrEqualTo(ColorPickerDefaults.dimensions().smallestArea)
        // Read clipped, so a button the sheet cuts short shows as shorter than a button is.
        val confirmDpRect = composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm)
            .getBoundsInRoot()
        assertThat(confirmDpRect.bottom).describedAs("the pick button's bottom")
            .isLessThanOrEqualTo(composeContentTestRule.onRoot().getBoundsInRoot().bottom)
        assertThat(confirmDpRect.bottom - confirmDpRect.top).describedAs("the pick button's height")
            .isGreaterThanOrEqualTo(BUTTON_LEAST_HEIGHT_DP)
    }
}

private const val RED = 0xFFFF0000.toInt()
private const val TEAL = 0xFF17A2B8.toInt()

/** A text button's least height, Material's, under the touch target it is padded out to. */
private val BUTTON_LEAST_HEIGHT_DP = 40.dp

private val FORTY_PRESETS = List(40) { 0xFF000000.toInt() or (it * 0x060504) }
