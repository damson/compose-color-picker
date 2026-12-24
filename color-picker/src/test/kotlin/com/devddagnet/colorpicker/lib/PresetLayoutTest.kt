package com.devddagnet.colorpicker.lib

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.robolectric.annotation.Config

/**
 * Ten presets, which two lines hold, and forty, which they do not, in each container the sheet takes: the presets
 * keep at most [PRESET_LINES_MOST] lines of their own above the recents, the field gives up the
 * height for them but keeps its least side, and the pick button stays whole inside the window.
 */
class PresetLayoutTest : ColorPickerSheetTestBase() {

    private var presetColors by mutableStateOf(emptyList<Int>())

    @Test
    @Config(qualifiers = "w411dp-h891dp-port")
    fun `Should keep every preset line, the field and the buttons in a bottom sheet`() =
        assertPresetLinesKept(lines = PRESET_LINES_MOST)

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun `Should keep every preset line, the field and the buttons in an end sheet`() =
        assertPresetLinesKept(lines = PRESET_LINES_MOST)

    @Test
    @Config(qualifiers = "w640dp-h800dp-port")
    fun `Should keep every preset line, the field and the buttons in a dialog`() =
        assertPresetLinesKept(lines = PRESET_LINES_MOST)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should keep every preset line, the field and the buttons in a side sheet`() =
        assertPresetLinesKept(lines = PRESET_LINES_MOST)

    @Test
    @Config(qualifiers = "w673dp-h841dp-port")
    fun `Should keep every preset line, the field and the buttons on a fold's page`() =
        assertPresetLinesKept(
            lines = PRESET_LINES_MOST,
            fold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true),
        )

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should keep every preset line, the field and the buttons in a popover`() =
        assertPresetLinesKept(lines = PRESET_LINES_MOST, hasFinePointer = true)

    @Test
    @Config(qualifiers = "w1280dp-h480dp-land")
    fun `Should keep every preset line, the field and the buttons in the shortest popover`() =
        assertPresetLinesKept(lines = PRESET_LINES_MOST, hasFinePointer = true)

    /** Where the height rather than the width decides the field's side, it shrinks for them. */
    @Test
    @Config(qualifiers = "w411dp-h700dp-port")
    fun `Should give the presets' lines the field's height in a mid-height window`() =
        assertPresetLinesKept(lines = PRESET_LINES_MOST, isFieldShrunk = true)

    /** Robolectric's own window, whose height decides a stacked field's side. */
    @Test
    fun `Should give the presets' lines the field's height in a short stacked window`() =
        assertPresetLinesKept(lines = PRESET_LINES_MOST, isFieldShrunk = true)

    /** Beside the field, the controls with both lines overrun this sheet and with one do not. */
    @Test
    @Config(qualifiers = "w891dp-h300dp-land")
    fun `Should keep one preset line Where two would overrun the sheet`() =
        assertPresetLinesKept(lines = 1)

    @Test
    @Config(qualifiers = "w411dp-h891dp-port")
    fun `Should focus only the presets the lines show On Tab`() {
        setPicker()
        presetColors = FORTY_PRESETS
        composeContentTestRule.waitForIdle()
        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.opacity).requestFocus()

        repeat(TABS_PAST_TWO_LINES) {
            composeContentTestRule.onRoot().performKeyInput { pressKey(Key.Tab) }
            val focused = composeContentTestRule.onNode(isFocused()).fetchSemanticsNode()
            assertThat(focused.layoutInfo.isPlaced).describedAs("the focused part is placed")
                .isTrue()
        }
    }

    private fun assertPresetLinesKept(
        lines: Int,
        isFieldShrunk: Boolean = false,
        fold: PickerFold? = null,
        hasFinePointer: Boolean = false,
    ) {
        setPicker(fold, hasFinePointer)
        val withoutDp = fieldSide()
        listOf(TEN_PRESETS, FORTY_PRESETS).forEach { presets ->
            presetColors = presets
            composeContentTestRule.waitForIdle()
            val described = "${presets.size} presets"

            val placed = placedPresets()
            val currentDpRect = composeContentTestRule.onNodeWithContentDescription(
                TEST_STRINGS.selected,
            ).getBoundsInRoot()
            assertThat(placed).describedAs("%s: placed above the current color", described)
                .allMatch { it.bottom <= currentDpRect.top }
            val lineTops = placed.map { it.top }.distinct()
            if (presets == FORTY_PRESETS) {
                assertThat(lineTops).describedAs("%s: their lines", described).hasSize(lines)
                assertThat(placed).describedAs("%s: those the lines hold", described)
                    .hasSizeLessThan(presets.size)
            } else {
                assertThat(lineTops).describedAs("%s: their lines", described).isNotEmpty
                    .hasSizeLessThanOrEqualTo(lines)
            }
            assertFieldAndButtonsKept(described)
            if (isFieldShrunk) {
                assertThat(fieldSide()).describedAs("%s: the field's side", described)
                    .isLessThan(withoutDp)
            }
        }
    }

    private fun assertFieldAndButtonsKept(described: String) {
        assertThat(fieldSide()).describedAs("%s: the field's side", described)
            .isGreaterThanOrEqualTo(ColorPickerDefaults.dimensions().smallestArea)
        // Read clipped, so a button the sheet cuts short shows as shorter than a button is.
        val confirmDpRect = composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm)
            .getBoundsInRoot()
        assertThat(confirmDpRect.bottom).describedAs("%s: the pick button's bottom", described)
            .isLessThanOrEqualTo(composeContentTestRule.onRoot().getBoundsInRoot().bottom)
        assertThat(confirmDpRect.bottom - confirmDpRect.top)
            .describedAs("%s: the pick button's height", described)
            .isGreaterThanOrEqualTo(BUTTON_LEAST_HEIGHT_DP)
    }

    private fun placedPresets(): List<DpRect> {
        val presets = composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)
        return presets.fetchSemanticsNodes().indices
            .filter { presets[it].fetchSemanticsNode().layoutInfo.isPlaced }
            .map { presets[it].getBoundsInRoot() }
    }

    private fun fieldSide(): Dp = composeContentTestRule.onNodeWithContentDescription(
        TEST_STRINGS.colorFieldArea,
    ).getBoundsInRoot().run { bottom - top }

    private fun setPicker(fold: PickerFold? = null, hasFinePointer: Boolean = false) =
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = {},
                onDismissRequest = {},
                recentColors = listOf(TEAL),
                presetColors = presetColors,
                colorPickerStrings = TEST_STRINGS,
                pickerFold = fold,
                hasFinePointer = hasFinePointer,
            )
        }
}

private const val RED = 0xFFFF0000.toInt()
private const val TEAL = 0xFF17A2B8.toInt()

/** A text button's least height, Material's, under the touch target it is padded out to. */
private val BUTTON_LEAST_HEIGHT_DP = 40.dp

/** A palette two lines hold in each of these windows. */
private val TEN_PRESETS = List(10) { 0xFF000000.toInt() or (it * 0x0F0D0B) }

/** More than two lines hold in any of these windows, the popover's included. */
private val FORTY_PRESETS = List(40) { 0xFF000000.toInt() or (it * 0x060504) }

/** More than the focusable parts with two preset lines, so the sequence wraps round. */
private const val TABS_PAST_TWO_LINES = 24
